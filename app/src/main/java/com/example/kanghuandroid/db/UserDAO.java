package com.example.kanghuandroid.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class UserDAO {

    private UserDBHelper helper;

    public UserDAO(Context context) {
        helper = new UserDBHelper(context);
    }

    // 注册
    public boolean register(String username, String password) {
        SQLiteDatabase db = helper.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("username", username);
        cv.put("password", password);

        long result = db.insert("users", null, cv);
        db.close();

        return result != -1;
    }

    // 登录验证
    public boolean login(String username, String password) {
        SQLiteDatabase db = helper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE username=? AND password=?",
                new String[]{username, password});

        boolean success = cursor.moveToFirst();

        cursor.close();
        db.close();
        return success;
    }

    // 删除账号
    public boolean deleteAccount(String username) {
        SQLiteDatabase db = helper.getWritableDatabase();
        int rows = db.delete("users", "username=?", new String[]{username});
        db.close();
        return rows > 0;
    }

    // 查询用户名是否存在
    public boolean exists(String username) {
        SQLiteDatabase db = helper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE username=?", new String[]{username});

        boolean ok = cursor.moveToFirst();

        cursor.close();
        db.close();
        return ok;
    }
}
