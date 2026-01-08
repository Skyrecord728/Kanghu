package com.example.kanghuandroid;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;

// 如果你的 App 类没有继承 Application，请确保添加它
// 并且在 AndroidManifest.xml 中注册
public class App extends Application {

    // 你的服务器基础URL
    public static final String BASE_URL = "http://10.0.2.2:8080";
    public static final Gson gson = new Gson();

    private static String token;
    private static Context appContext;

    // --- 新增内容开始 ---

    // 用于 SharedPreferences 的常量，避免硬编码字符串
    private static final String PREFS_NAME = "KangHuPrefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";


    // --- 新增内容结束 ---

    @Override
    public void onCreate() {
        super.onCreate();
        appContext = getApplicationContext(); // 获取全局Context
    }

    public static String getToken() {
        return token;
    }

    public static void setToken(String token) {
        App.token = token;
    }

    // --- 新增方法开始 ---

    /**
     * 保存用户登录信息（ID 和 用户名）
     * @param userId 用户ID
     * @param username 用户名
     */
    public static void saveLoginInfo(long userId, String username) {
        if (appContext == null) return;
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putLong(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.apply();
    }
    public static boolean isUserLoggedIn() {
        // 我们通过检查存储的用户ID是否为一个有效值（例如，大于0）来判断登录状态。
        // 0 或 -1 通常用作未登录的默认值。
        return getUserId() > 0;
    }
    /**
     * 【修复错误的核心】
     * 从本地获取已登录用户的ID
     * @return 用户ID，如果未找到则返回 -1
     */
    public static long getUserId() {
        if (appContext == null) return -1L;
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        // 返回保存的用户ID，如果不存在，则返回默认值 -1L
        return prefs.getLong(KEY_USER_ID, -1L);
    }

    /**
     * 从本地获取已登录用户的用户名
     * @return 用户名，如果未找到则返回 "未登录"
     */
    public static String getUsername() {
        if (appContext == null) return "未登录";
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(KEY_USERNAME, "未登录");
    }

    /**
     * 清除所有登录信息
     */
    public static void clearLoginInfo() {
        if (appContext == null) return;
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
        // 同时清空内存中的token
        App.token = null;
    }

    // --- 新增方法结束 ---
}

