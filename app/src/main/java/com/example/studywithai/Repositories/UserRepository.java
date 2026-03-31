package com.example.studywithai.Repositories;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.example.studywithai.Database.SqliteDbHelper;
import com.example.studywithai.Models.UserModel;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class UserRepository extends SqliteDbHelper {
    public UserRepository(@Nullable Context context) {
        super(context);
    }
    @RequiresApi(api = Build.VERSION_CODES.O)
    private String getCurrentDate(){
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        ZonedDateTime zone = ZonedDateTime.now();
        return dtf.format(zone);
    }
    @RequiresApi(api = Build.VERSION_CODES.O)
    public long saveUserAccount(String username, String password, String email, String phone){
        String currentDate = getCurrentDate();
        ContentValues values = new ContentValues();
        values.put(USER_USERNAME, username);
        values.put(USER_PASSWORD, password);
        values.put(USER_EMAIL, email);
        values.put(USER_PHONE, phone);
        values.put(USER_ROLE, 1);
        values.put(USER_XP, 0);
        values.put(USER_LEVEL, 1);
        values.put(CREATED_AT, currentDate);
        SQLiteDatabase db = this.getWritableDatabase();
        long insert = db.insert(TABLE_USER, null, values);
        db.close();
        return insert;
    }

    public boolean checkExistsUsername(String username){
        boolean checking = false;
        String[] cols = { USER_ID, USER_USERNAME };
        String condition = USER_USERNAME + " =? ";
        String[] params = { username };
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USER, cols, condition, params, null, null, null);
        if (cursor.getCount() > 0){
            checking = true;
        }
        cursor.close();
        db.close();
        return checking;
    }

    @SuppressLint("Range")
    public UserModel loginUser(String username, String password){
        UserModel user = null;
        String[] cols = { USER_ID, USER_USERNAME, USER_EMAIL, USER_ROLE, USER_XP, USER_LEVEL, USER_AVATAR, USER_THEME };
        String condition = USER_USERNAME + " =? AND " + USER_PASSWORD + " =? ";
        String[] params = { username, password };
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor data = db.query(TABLE_USER, cols, condition, params, null, null, null);
        if (data.getCount() > 0){
            user = new UserModel();
            data.moveToFirst();
            user.setId(data.getInt(data.getColumnIndex(USER_ID)));
            user.setUsername(data.getString(data.getColumnIndex(USER_USERNAME)));
            user.setEmail(data.getString(data.getColumnIndex(USER_EMAIL)));
            user.setRole(data.getInt(data.getColumnIndex(USER_ROLE)));
            user.setXp(data.getInt(data.getColumnIndex(USER_XP)));
            user.setLevel(data.getInt(data.getColumnIndex(USER_LEVEL)));
            user.setAvatar(data.getString(data.getColumnIndex(USER_AVATAR)));
            user.setTheme(data.getString(data.getColumnIndex(USER_THEME)));
        }
        data.close();
        db.close();
        return user;
    }

    @SuppressLint("Range")
    public UserModel getUserById(int id) {
        UserModel user = null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor data = db.query(TABLE_USER, null, USER_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        if (data.moveToFirst()) {
            user = new UserModel();
            user.setId(data.getInt(data.getColumnIndex(USER_ID)));
            user.setUsername(data.getString(data.getColumnIndex(USER_USERNAME)));
            user.setEmail(data.getString(data.getColumnIndex(USER_EMAIL)));
            user.setXp(data.getInt(data.getColumnIndex(USER_XP)));
            user.setLevel(data.getInt(data.getColumnIndex(USER_LEVEL)));
        }
        data.close();
        db.close();
        return user;
    }

    public void addXP(int userId, int xpToAdd) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Lấy XP hiện tại
        Cursor cursor = db.rawQuery("SELECT xp, level FROM users WHERE id = ?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            @SuppressLint("Range") int currentXP = cursor.getInt(cursor.getColumnIndex("xp"));
            @SuppressLint("Range") int currentLevel = cursor.getInt(cursor.getColumnIndex("level"));
            
            int newXP = currentXP + xpToAdd;
            int newLevel = (newXP / 100) + 1; // 100 XP lên 1 level
            
            ContentValues values = new ContentValues();
            values.put("xp", newXP);
            values.put("level", newLevel);
            
            int rows = db.update("users", values, "id = ?", new String[]{String.valueOf(userId)});
            Log.d("Gamification", "Update XP for User " + userId + ": XP=" + newXP + ", Level=" + newLevel + ", Success=" + (rows > 0));
        } else {
            Log.e("Gamification", "User ID " + userId + " not found in database!");
        }
        cursor.close();
        db.close();
    }

    @SuppressLint("Range")
    public List<UserModel> getLeaderboard() {
        List<UserModel> leaderboard = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT id, username, xp, level FROM users ORDER BY xp DESC LIMIT 10";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                UserModel user = new UserModel();
                user.setId(cursor.getInt(cursor.getColumnIndex("id")));
                user.setUsername(cursor.getString(cursor.getColumnIndex("username")));
                user.setXp(cursor.getInt(cursor.getColumnIndex("xp")));
                user.setLevel(cursor.getInt(cursor.getColumnIndex("level")));
                leaderboard.add(user);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return leaderboard;
    }
}
