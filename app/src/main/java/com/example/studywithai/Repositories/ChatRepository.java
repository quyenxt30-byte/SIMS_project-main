package com.example.studywithai.Repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.example.studywithai.Database.SqliteDbHelper;
import com.example.studywithai.Models.ChatMessage;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ChatRepository extends SqliteDbHelper {

    public ChatRepository(@Nullable Context context) {
        super(context);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private String getCurrentDate() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        ZonedDateTime zone = ZonedDateTime.now();
        return dtf.format(zone);
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public long saveMessage(String message, boolean isUser) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(CHAT_MESSAGE, message);
        values.put(CHAT_IS_USER, isUser ? 1 : 0);
        values.put(CREATED_AT, getCurrentDate());
        
        long id = db.insert(TABLE_CHAT, null, values);
        db.close();
        return id;
    }

    public List<ChatMessage> getAllMessages() {
        List<ChatMessage> messages = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CHAT, null, null, null, null, null, CREATED_AT + " ASC");

        if (cursor.moveToFirst()) {
            do {
                String text = cursor.getString(cursor.getColumnIndexOrThrow(CHAT_MESSAGE));
                int isUserInt = cursor.getInt(cursor.getColumnIndexOrThrow(CHAT_IS_USER));
                messages.add(new ChatMessage(text, isUserInt == 1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return messages;
    }
}
