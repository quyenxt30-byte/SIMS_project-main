package com.example.studywithai.Repositories;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import com.example.studywithai.Database.SqliteDbHelper;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class CategoryRepository extends SqliteDbHelper {
    public CategoryRepository(@Nullable Context context) {
        super(context);
    }
    @RequiresApi(api = Build.VERSION_CODES.O)
    private String getCurrentDate(){
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        ZonedDateTime zone = ZonedDateTime.now();
        return dtf.format(zone);
    }
    @RequiresApi(api = Build.VERSION_CODES.O)
    public long saveNewCategory(String nameCate, String description){
        String currentDate = getCurrentDate();
        ContentValues values = new ContentValues();
        values.put(CATEGORY_NAME, nameCate);
        values.put(CATEGORY_DESC, description);
        values.put(CREATED_AT, currentDate);
        SQLiteDatabase db = this.getWritableDatabase();
        long insert = db.insert(TABLE_CATEGORY, null, values);
        db.close();
        return insert;
    }
}
