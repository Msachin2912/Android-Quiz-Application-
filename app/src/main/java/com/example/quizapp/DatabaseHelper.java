package com.example.quizapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "QuizApp.db";
    private static final int DATABASE_VERSION = 2; // Incremented version

    // Table Names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_SCORES = "scores";
    public static final String TABLE_QUIZZES = "quizzes";

    // Common column names
    public static final String KEY_ID = "id";

    // Users Table - column names
    public static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_ROLE = "role"; // "admin" or "user"

    // Scores Table - column names
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_SCORE = "score";
    public static final String KEY_DATE = "date";

    // Quizzes Table - column names
    public static final String KEY_QUESTION = "question";
    public static final String KEY_OPTION1 = "option1";
    public static final String KEY_OPTION2 = "option2";
    public static final String KEY_OPTION3 = "option3";
    public static final String KEY_OPTION4 = "option4";
    public static final String KEY_CORRECT_ANSWER = "correct_answer";

    // Table Create Statements
    private static final String CREATE_TABLE_USERS = "CREATE TABLE "
            + TABLE_USERS + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_USERNAME + " TEXT,"
            + KEY_PASSWORD + " TEXT,"
            + KEY_ROLE + " TEXT" + ")";

    private static final String CREATE_TABLE_SCORES = "CREATE TABLE "
            + TABLE_SCORES + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_USER_ID + " INTEGER,"
            + KEY_SCORE + " INTEGER,"
            + KEY_DATE + " DATETIME DEFAULT CURRENT_TIMESTAMP" + ")";

    private static final String CREATE_TABLE_QUIZZES = "CREATE TABLE "
            + TABLE_QUIZZES + "(" + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_QUESTION + " TEXT,"
            + KEY_OPTION1 + " TEXT,"
            + KEY_OPTION2 + " TEXT,"
            + KEY_OPTION3 + " TEXT,"
            + KEY_OPTION4 + " TEXT,"
            + KEY_CORRECT_ANSWER + " INTEGER" + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_SCORES);
        db.execSQL(CREATE_TABLE_QUIZZES); // Add quizzes table
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCORES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_QUIZZES); // Drop quizzes table
        onCreate(db);
    }

    // Add a new user
    public long addUser(String username, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USERNAME, username);
        values.put(KEY_PASSWORD, password);
        values.put(KEY_ROLE, role);
        return db.insert(TABLE_USERS, null, values);
    }

    // Add a new score
    public long addScore(int userId, int score) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_ID, userId);
        values.put(KEY_SCORE, score);
        return db.insert(TABLE_SCORES, null, values);
    }

    // Get all scores for a user
    public Cursor getUserScores(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_SCORES, new String[]{KEY_SCORE, KEY_DATE}, KEY_USER_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, KEY_DATE + " DESC");
    }

    // Get all users and their scores (for admin)
    public Cursor getAllUsersWithScores() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + TABLE_USERS + "." + KEY_USERNAME + ", " +
                TABLE_SCORES + "." + KEY_SCORE + ", " +
                TABLE_SCORES + "." + KEY_DATE +
                " FROM " + TABLE_USERS +
                " LEFT JOIN " + TABLE_SCORES +
                " ON " + TABLE_USERS + "." + KEY_ID + " = " + TABLE_SCORES + "." + KEY_USER_ID;
        return db.rawQuery(query, null);
    }

    public boolean isUsernameTaken(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_ID}, KEY_USERNAME + "=?",
                new String[]{username}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Get user details for login
    public Cursor getUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_USERS, new String[]{KEY_ID, KEY_USERNAME, KEY_ROLE}, KEY_USERNAME + "=? AND " + KEY_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
    }

    // Add a new quiz
    public long addQuiz(String question, String option1, String option2, String option3, String option4, int correctAnswer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_QUESTION, question);
        values.put(KEY_OPTION1, option1);
        values.put(KEY_OPTION2, option2);
        values.put(KEY_OPTION3, option3);
        values.put(KEY_OPTION4, option4);
        values.put(KEY_CORRECT_ANSWER, correctAnswer);
        return db.insert(TABLE_QUIZZES, null, values);
    }

    // Get all quizzes
    public Cursor getAllQuizzes() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_QUIZZES, null, null, null, null, null, null);
    }
}