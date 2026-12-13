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
    private static final int DATABASE_VERSION = 4;

    private static final String TABLE_USER = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_PHONE_NUMBER = "phone";

    private static final String TABLE_WEIGHT = "weights";
    private static final String COLUMN_WEIGHT_ID = "id";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_WEIGHT = "weight";
    private static final String COLUMN_GOAL_WEIGHT = "goal_weight";

    // Foreign key used to connect records to a user
    private static final String COLUMN_USER_FOREIGN_KEY =
            "user_id";

    // Goals table
    private static final String TABLE_GOAL =
            "goals";

    private static final String COLUMN_GOAL_ID =
            "id";

    private static final String COLUMN_TARGET_WEIGHT =
            "target_weight";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USER + " ("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_USERNAME + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT,"
                + COLUMN_PHONE_NUMBER + " TEXT"
                + ")";

        String CREATE_WEIGHTS_TABLE =
                "CREATE TABLE " + TABLE_WEIGHT + " ("
                        + COLUMN_WEIGHT_ID
                        + " INTEGER PRIMARY KEY AUTOINCREMENT, "

                        + COLUMN_USER_FOREIGN_KEY
                        + " INTEGER NOT NULL, "

                        + COLUMN_DATE
                        + " TEXT, "

                        + COLUMN_WEIGHT
                        + " REAL, "

                        + COLUMN_GOAL_WEIGHT
                        + " REAL, "

                        + "FOREIGN KEY("
                        + COLUMN_USER_FOREIGN_KEY
                        + ") REFERENCES "
                        + TABLE_USER
                        + "("
                        + COLUMN_USER_ID
                        + ")"
                        + ")";

        String CREATE_GOALS_TABLE =
                "CREATE TABLE " + TABLE_GOAL + " ("
                        + COLUMN_GOAL_ID
                        + " INTEGER PRIMARY KEY AUTOINCREMENT, "

                        + COLUMN_USER_FOREIGN_KEY
                        + " INTEGER NOT NULL UNIQUE, "

                        + COLUMN_TARGET_WEIGHT
                        + " REAL NOT NULL, "

                        + "FOREIGN KEY("
                        + COLUMN_USER_FOREIGN_KEY
                        + ") REFERENCES "
                        + TABLE_USER
                        + "("
                        + COLUMN_USER_ID
                        + ")"
                        + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_WEIGHTS_TABLE);
        db.execSQL(CREATE_GOALS_TABLE);
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        db.execSQL(
                "DROP TABLE IF EXISTS " + TABLE_GOAL
        );

        db.execSQL(
                "DROP TABLE IF EXISTS " + TABLE_WEIGHT
        );

        db.execSQL(
                "DROP TABLE IF EXISTS " + TABLE_USER
        );

        onCreate(db);
    }

    public boolean createUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);
        long result = db.insert(TABLE_USER, null, values);
        db.close();
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USER + " WHERE " + COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public int getUserId(String username) {

        SQLiteDatabase db =
                this.getReadableDatabase();

        int userId = -1;

        Cursor cursor = db.rawQuery(
                "SELECT "
                        + COLUMN_USER_ID
                        + " FROM "
                        + TABLE_USER
                        + " WHERE "
                        + COLUMN_USERNAME
                        + " = ?",
                new String[]{username}
        );

        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return userId;
    }

    public boolean saveGoal(
            String username,
            double targetWeight) {

        int userId = getUserId(username);

        // User must exist before a goal can be saved
        if (userId == -1) {
            return false;
        }

        SQLiteDatabase db =
                this.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        values.put(
                COLUMN_USER_FOREIGN_KEY,
                userId
        );

        values.put(
                COLUMN_TARGET_WEIGHT,
                targetWeight
        );

        // Check whether the user already has a goal
        Cursor cursor = db.rawQuery(
                "SELECT "
                        + COLUMN_GOAL_ID
                        + " FROM "
                        + TABLE_GOAL
                        + " WHERE "
                        + COLUMN_USER_FOREIGN_KEY
                        + " = ?",
                new String[]{
                        String.valueOf(userId)
                }
        );

        boolean goalExists =
                cursor.moveToFirst();

        cursor.close();

        boolean success;

        if (goalExists) {

            // Update the user's existing goal
            int rowsUpdated =
                    db.update(
                            TABLE_GOAL,
                            values,
                            COLUMN_USER_FOREIGN_KEY
                                    + " = ?",
                            new String[]{
                                    String.valueOf(userId)
                            }
                    );

            success = rowsUpdated > 0;

        } else {

            // Insert the user's first goal
            long result =
                    db.insert(
                            TABLE_GOAL,
                            null,
                            values
                    );

            success = result != -1;
        }

        db.close();

        return success;
    }

    public Double getGoal(String username) {

        int userId = getUserId(username);

        if (userId == -1) {
            return null;
        }

        SQLiteDatabase db =
                this.getReadableDatabase();

        Double goalWeight = null;

        Cursor cursor = db.rawQuery(
                "SELECT "
                        + COLUMN_TARGET_WEIGHT
                        + " FROM "
                        + TABLE_GOAL
                        + " WHERE "
                        + COLUMN_USER_FOREIGN_KEY
                        + " = ?"
                        + " ORDER BY "
                        + COLUMN_GOAL_ID
                        + " DESC LIMIT 1",
                new String[]{
                        String.valueOf(userId)
                }
        );

        if (cursor.moveToFirst()) {
            goalWeight = cursor.getDouble(0);
        }

        cursor.close();
        db.close();

        return goalWeight;
    }

    public void savePhoneNumber(String username, String phoneNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PHONE_NUMBER, phoneNumber);
        db.update(TABLE_USER, values, COLUMN_USERNAME + " = ?", new String[]{username});
        db.close();
    }

    public String getPhoneNumber(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String phoneNumber = null;
        Cursor cursor = db.rawQuery("SELECT " + COLUMN_PHONE_NUMBER + " FROM " + TABLE_USER + " WHERE " + COLUMN_USERNAME + "=?",
                new String[]{username});
        if (cursor.moveToFirst()) {
            phoneNumber = cursor.getString(0);
        }
        cursor.close();
        db.close();
        return phoneNumber;
    }

    public boolean addWeight(
            String username,
            String date,
            double actualWeight,
            double goalWeight) {

        // Get relational user ID
        int userId =
                getUserId(username);

        // Weight cannot belong to a nonexistent user
        if (userId == -1) {
            return false;
        }

        SQLiteDatabase db =
                this.getWritableDatabase();

        ContentValues values =
                new ContentValues();

        // Store user foreign key instead of username
        values.put(
                COLUMN_USER_FOREIGN_KEY,
                userId
        );

        values.put(
                COLUMN_DATE,
                date
        );

        values.put(
                COLUMN_WEIGHT,
                actualWeight
        );

        values.put(
                COLUMN_GOAL_WEIGHT,
                goalWeight
        );

        long result =
                db.insert(
                        TABLE_WEIGHT,
                        null,
                        values
                );

        db.close();

        return result != -1;
    }

    public List<WeightEntry> getAllWeightEntries(
            String username) {

        List<WeightEntry> list =
                new ArrayList<>();

        // Get relational user ID
        int userId =
                getUserId(username);

        if (userId == -1) {
            return list;
        }

        SQLiteDatabase db =
                this.getReadableDatabase();

        Cursor cursor =
                db.rawQuery(
                        "SELECT * FROM "
                                + TABLE_WEIGHT
                                + " WHERE "
                                + COLUMN_USER_FOREIGN_KEY
                                + " = ?"
                                + " ORDER BY "
                                + COLUMN_WEIGHT_ID
                                + " DESC",

                        new String[]{
                                String.valueOf(userId)
                        }
                );

        if (cursor.moveToFirst()) {

            do {

                int id =
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow(
                                        COLUMN_WEIGHT_ID
                                )
                        );

                String date =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                        COLUMN_DATE
                                )
                        );

                double actualWeight =
                        cursor.getDouble(
                                cursor.getColumnIndexOrThrow(
                                        COLUMN_WEIGHT
                                )
                        );

                double goalWeight =
                        cursor.getDouble(
                                cursor.getColumnIndexOrThrow(
                                        COLUMN_GOAL_WEIGHT
                                )
                        );

                list.add(
                        new WeightEntry(
                                id,
                                date,
                                actualWeight,
                                goalWeight
                        )
                );

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return list;
    }

    public WeightEntry getWeightById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        WeightEntry entry = null;
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WEIGHT + " WHERE " + COLUMN_WEIGHT_ID + "=?",
                new String[]{String.valueOf(id)});
        if (cursor.moveToFirst()) {
            String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
            double actualWeight = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_WEIGHT));
            double goalWeight = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_GOAL_WEIGHT));
            entry = new WeightEntry(id, date, actualWeight, goalWeight);
        }
        cursor.close();
        db.close();
        return entry;
    }

    public boolean updateWeight(int id, String date, double actualWeight, double goalWeight) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_WEIGHT, actualWeight);
        values.put(COLUMN_GOAL_WEIGHT, goalWeight);
        int rows = db.update(TABLE_WEIGHT, values, COLUMN_WEIGHT_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    public boolean deleteWeight(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_WEIGHT, COLUMN_WEIGHT_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }
}
