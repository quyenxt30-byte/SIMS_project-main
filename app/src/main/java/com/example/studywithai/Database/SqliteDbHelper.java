package com.example.studywithai.Database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class SqliteDbHelper extends SQLiteOpenHelper {

    private static final String DB_Name = "study_ai";
    private static final int  DB_Version = 4; // Incremented version to 4

    protected static final String TABLE_USER = "users";
    protected static final String USER_ID = "id";
    protected static final String USER_USERNAME = "username";
    protected static final String USER_PASSWORD = "password";
    protected static final String USER_EMAIL = "email";
    protected static final String USER_PHONE = "phone";
    protected static final String USER_ROLE = "role";
    protected static final String USER_XP = "xp";
    protected static final String USER_LEVEL = "level";
    protected static final String USER_AVATAR = "avatar";
    protected static final String USER_THEME = "theme";

    protected static final String TABLE_CATEGORY = "categories";
    protected static final String CATEGORY_ID = "id";
    protected static final String CATEGORY_NAME = "name";
    protected static final String CATEGORY_DESC = "description";

    // New table for Chat Messages
    protected static final String TABLE_CHAT = "chat_messages";
    protected static final String CHAT_ID = "id";
    protected static final String CHAT_MESSAGE = "message";
    protected static final String CHAT_IS_USER = "is_user";

    // New table for Achievements/Badges
    protected static final String TABLE_ACHIEVEMENTS = "achievements";
    protected static final String ACHIEVEMENT_ID = "id";
    protected static final String ACHIEVEMENT_NAME = "name";
    protected static final String ACHIEVEMENT_DESC = "description";
    protected static final String ACHIEVEMENT_ICON = "icon";

    protected static final String TABLE_USER_ACHIEVEMENTS = "user_achievements";
    protected static final String UA_USER_ID = "user_id";
    protected static final String UA_ACHIEVEMENT_ID = "achievement_id";

    protected static final String CREATED_AT = "created_at";
    protected static final String UPDATED_AT = "updated_at";

    public SqliteDbHelper(@Nullable Context context) {
        super(context, DB_Name, null, DB_Version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String UserTable = " CREATE TABLE " + TABLE_USER + " ( "
                         + USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                         + USER_USERNAME + " VARCHAR(30) NOT NULL, "
                         + USER_PASSWORD + " VARCHAR(200) NOT NULL, "
                         + USER_EMAIL + " VARCHAR(30) NOT NULL, "
                         + USER_PHONE + " VARCHAR(20), "
                         + USER_ROLE + " TINYINT DEFAULT(1), "
                         + USER_XP + " INTEGER DEFAULT 0, "
                         + USER_LEVEL + " INTEGER DEFAULT 1, "
                         + USER_AVATAR + " VARCHAR(100), "
                         + USER_THEME + " VARCHAR(100), "
                         + CREATED_AT + " DATETIME, "
                         + UPDATED_AT + " DATETIME ) ";
        db.execSQL(UserTable);

        String CategoryTable =  " CREATE TABLE " + TABLE_CATEGORY + " ( "
                                + CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                                + CATEGORY_NAME + " VARCHAR(100) NOT NULL, "
                                + CATEGORY_DESC + " VARCHAR(200), "
                                + CREATED_AT + " DATETIME, "
                                + UPDATED_AT + " DATETIME ) ";
        db.execSQL(CategoryTable);

        // Create Chat Messages Table
        String ChatTable = " CREATE TABLE " + TABLE_CHAT + " ( "
                         + CHAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                         + CHAT_MESSAGE + " TEXT NOT NULL, "
                         + CHAT_IS_USER + " INTEGER NOT NULL, " // 1 for true, 0 for false
                         + CREATED_AT + " DATETIME ) ";
        db.execSQL(ChatTable);

        String AchievementTable = " CREATE TABLE " + TABLE_ACHIEVEMENTS + " ( "
                                + ACHIEVEMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                                + ACHIEVEMENT_NAME + " VARCHAR(100) NOT NULL, "
                                + ACHIEVEMENT_DESC + " VARCHAR(200), "
                                + ACHIEVEMENT_ICON + " VARCHAR(100) ) ";
        db.execSQL(AchievementTable);

        String UserAchievementTable = " CREATE TABLE " + TABLE_USER_ACHIEVEMENTS + " ( "
                                    + UA_USER_ID + " INTEGER, "
                                    + UA_ACHIEVEMENT_ID + " INTEGER, "
                                    + "PRIMARY KEY (" + UA_USER_ID + ", " + UA_ACHIEVEMENT_ID + ") ) ";
        db.execSQL(UserAchievementTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if(oldVersion != newVersion){
            db.execSQL(" DROP TABLE IF EXISTS " + TABLE_USER);
            db.execSQL(" DROP TABLE IF EXISTS " + TABLE_CATEGORY);
            db.execSQL(" DROP TABLE IF EXISTS " + TABLE_CHAT);
            db.execSQL(" DROP TABLE IF EXISTS " + TABLE_ACHIEVEMENTS);
            db.execSQL(" DROP TABLE IF EXISTS " + TABLE_USER_ACHIEVEMENTS);
            onCreate(db);
        }
    }
}
