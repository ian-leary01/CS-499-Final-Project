package com.example.cs360project;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import java.util.List;
import java.util.ArrayList;
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "weight_tracker.db";
    private static final int DATABASE_VERSION = 1;

    //User Table

    private static final String TABLE_USER = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_PHONE_NUMBER = "phone";

    //Weight Table

    private static final String TABLE_WEIGHT = "weights";
    private static final String COLUMN_WEIGHT_ID = "id";

    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_WEIGHT = "weight";
    private static final String COLUMN_GOAL_WEIGHT = "goal_weight";


    public DatabaseHelper(Context context) {
        //Constructor
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //Create Tables
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USER + " ("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USERNAME + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_PHONE_NUMBER + " TEXT"
                + ")";

        String CREATE_WEIGHTS_TABLE = "CREATE TABLE " + TABLE_WEIGHT + " ("
                + COLUMN_WEIGHT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USERNAME + " TEXT, "
                + COLUMN_DATE + " TEXT, "
                + COLUMN_WEIGHT + " REAL, "
                + COLUMN_GOAL_WEIGHT + " REAL"
                + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_WEIGHTS_TABLE);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        //Drop Tables
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WEIGHT);
        onCreate(db);
    }

    //Create User

    public boolean createUser(String username, String password) {
        //Insert User into Database
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        long result = db.insert(TABLE_USER, null, values);
        db.close();
        return result != -1;

    }

    //Check Login
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USER + " WHERE " + COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        Cursor cursor = db.rawQuery(query, new String[] {username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }
    //Save Phone Number
    public void savePhoneNumber(String username, String phoneNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PHONE_NUMBER, phoneNumber);
        db.update("users", values, "username = ?", new String[] {username});

    }
    //Get Phone Number
    public String getPhoneNumber(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT phone FROM users WHERE username=?",
                new String[]{username});
        if(cursor.moveToFirst()) {
            return cursor.getString(0);
        }
        cursor.close();
        return null;

    }

    //Add Weight
    public boolean addWeight(String username, String date, double actualWeight, double goalWeight) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_USERNAME, username);
        values.put("date", date);
        values.put("weight", actualWeight);
        values.put("goal_weight", goalWeight);

        long result = db.insert("weights", null, values);
        db.close();
        return result != -1;

    }

    //Get All Weights

    public List<WeightEntry> getAllWeightEntries(String username) {
        List<WeightEntry> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM weights WHERE username=? ORDER BY id DESC",
                new String[]{username}
        );

        if (cursor.moveToFirst()) {
            do {
                //Retrieve weight data from database

                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
                double actualWeight = cursor.getDouble(cursor.getColumnIndexOrThrow("weight"));
                double goalWeight = cursor.getDouble(cursor.getColumnIndexOrThrow("goal_weight"));

                //Add weight entry to list
                list.add(new WeightEntry(id, date, actualWeight, goalWeight));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;

    }

    public WeightEntry getWeightById(int id) {
        //Retrieve weight data from database

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM weights WHERE id=?",
                new String[]{String.valueOf(id)});
        if (cursor.moveToFirst()) {
            //Retrieve weight data from database

            String date = cursor.getString(cursor.getColumnIndexOrThrow("date"));
            double actualWeight = cursor.getDouble(cursor.getColumnIndexOrThrow("weight"));
            double goalWeight = cursor.getDouble(cursor.getColumnIndexOrThrow("goal_weight"));
            cursor.close();
            return new WeightEntry(id, date, actualWeight, goalWeight);
        }

        cursor.close();
        return null;
    }

    public boolean updateWeight(int id, String date, double actualWeight, double goalWeight) {
        //Update weight data in database

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("date", date);
        values.put("weight", actualWeight);
        values.put("goal_weight", goalWeight);

        int rows = db.update("weights", values, "id=?",
                new String[] {String.valueOf(id)});
        return rows > 0;
    }

    //Delete Weight

    public boolean deleteWeight(int id){
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete("weights", "id = ?",
                new String[] {String.valueOf(id)});
        return rows > 0;
    }

}
