package com.example.financetracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Calendar;
//import java.util.Date;
import java.util.Locale;
//import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FinanceTracker.db";
    private static final int DATABASE_VERSION = 4;

    // User table
    private static final String TABLE_USERS = "users";
    private static final String COL_ID = "id";

    private static final String COL_NAME = "name";
    private static final String COL_EMAIL = "email";
    private static final String COL_PASSWORD = "password";

    // Transactions table
    private static final String TABLE_TRANSACTIONS = "transactions";
    private static final String TRANSACTION_ID = "id";
    private static final String USER_EMAIL = "user_email";
    private static final String DESCRIPTION = "description";
    private static final String AMOUNT = "amount";
    private static final String TYPE = "type";
    private static final String CATEGORY = "category";

    private static final String DATE = "date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUserTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT, " +
                COL_EMAIL + " TEXT UNIQUE, " +
                COL_PASSWORD + " TEXT)";
        db.execSQL(createUserTable);

        String createTransactionTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                TRANSACTION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                USER_EMAIL + " TEXT, " +
                DESCRIPTION + " TEXT, " +
                AMOUNT + " REAL, " +
                TYPE + " TEXT, " +
                CATEGORY + " TEXT, " +
                DATE + " TEXT)";
        db.execSQL(createTransactionTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        onCreate(db);
    }

    public boolean checkUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean insertUser(String name, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);
        long result = db.insert("users", null, values);
        return result != -1;
    }




    public boolean validateUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USERS +
                " WHERE " + COL_EMAIL + " = ? AND " + COL_PASSWORD + " = ?", new String[]{email, password});
        boolean valid = cursor.getCount() > 0;
        cursor.close();
        return valid;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PASSWORD, newPassword);
        int rows = db.update(TABLE_USERS, values, COL_EMAIL + " = ?", new String[]{email});
        return rows > 0;
    }

    public String getUserName(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_NAME + " FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            cursor.close();
            return name;
        }
        cursor.close();
        return "";
    }

    public boolean insertTransaction(String email, String description, double amount, String type, String category, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(USER_EMAIL, email);
        values.put(DESCRIPTION, description);
        values.put(AMOUNT, amount);
        values.put(TYPE, type);
        values.put(CATEGORY, category);
        values.put(DATE, date);
        long result = db.insert(TABLE_TRANSACTIONS, null, values);
        return result != -1;
    }

    public List<TransactionModel> getAllTransactions(String email) {
        List<TransactionModel> transactions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + USER_EMAIL + " = ?", new String[]{email});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(TRANSACTION_ID));
                String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(USER_EMAIL));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(DESCRIPTION));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(AMOUNT));
                String type = cursor.getString(cursor.getColumnIndexOrThrow(TYPE));
                String category = cursor.getString(cursor.getColumnIndexOrThrow(CATEGORY));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DATE));

                transactions.add(new TransactionModel(id, userEmail, description, amount, type, category, date));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return transactions;
    }

    public boolean deleteTransaction(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_TRANSACTIONS, TRANSACTION_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }
    public List<TransactionModel> getTransactionsForFilter(String email, String filter) {
        List<TransactionModel> transactions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM transactions WHERE user_email = ?";
        List<String> args = new ArrayList<>();
        args.add(email);

        // Date formatting
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();

        if ("today".equalsIgnoreCase(filter)) {
            String today = sdf.format(calendar.getTime());
            query += " AND date = ?";
            args.add(today);

        } else if ("this week".equalsIgnoreCase(filter)) {
            calendar.set(Calendar.DAY_OF_WEEK, calendar.getFirstDayOfWeek()); // Start of week
            String weekStart = sdf.format(calendar.getTime());

            calendar.add(Calendar.DAY_OF_WEEK, 6); // End of week
            String weekEnd = sdf.format(calendar.getTime());

            query += " AND date BETWEEN ? AND ?";
            args.add(weekStart);
            args.add(weekEnd);

        } else if ("this month".equalsIgnoreCase(filter)) {
            calendar.set(Calendar.DAY_OF_MONTH, 1); // Start of month
            String monthStart = sdf.format(calendar.getTime());

            calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH)); // End of month
            String monthEnd = sdf.format(calendar.getTime());

            query += " AND date BETWEEN ? AND ?";
            args.add(monthStart);
            args.add(monthEnd);
        }

        Cursor cursor = db.rawQuery(query, args.toArray(new String[0]));
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                double amount = cursor.getDouble(cursor.getColumnIndexOrThrow("amount"));
                String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                String category = cursor.getString(cursor.getColumnIndexOrThrow("category"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));

                transactions.add(new TransactionModel(id, email, desc, amount, type, category, date));
            } while (cursor.moveToNext());
            cursor.close();
        }

        return transactions;
    }
}
