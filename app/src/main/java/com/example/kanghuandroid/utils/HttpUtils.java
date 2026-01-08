package com.example.kanghuandroid.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import com.example.kanghuandroid.App;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType; // 引入 MediaType
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class HttpUtils {

    public static OkHttpClient client;
    private static Handler mainHandler = new Handler(Looper.getMainLooper());

    // 定义 JSON 的 MediaType
    public static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // 1. 私有化构造函数
    private HttpUtils() {}

    // 2. 获取单例的 OkHttpClient 实例
    public static OkHttpClient getClient() {
        if (client == null) {
            synchronized (HttpUtils.class) {
                if (client == null) {
                    client = new OkHttpClient.Builder()
                            .connectTimeout(30, TimeUnit.SECONDS)
                            .readTimeout(30, TimeUnit.SECONDS)
                            .writeTimeout(30, TimeUnit.SECONDS)
                            .build();
                }
            }
        }
        return client;
    }

    // 3. 定义回调接口
    public interface HttpCallback {
        void onSuccess(String response);

        default void onFailure(IOException e) // 修改为非默认方法，强制实现错误处理
        {

        }
    }

    // 4. 封装一个带 Token 的 GET 请求方法 (保持不变)
    public static void getWithToken(Context context, String url, HttpCallback callback) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("user_info", Context.MODE_PRIVATE);
        String token = sharedPreferences.getString("token", null);

        Request.Builder requestBuilder = new Request.Builder().url(url);

        if (token != null && !token.isEmpty()) {
            requestBuilder.header("Authorization", "Bearer "+token); // 假设 token 已包含 "Bearer "
        }

        execute(requestBuilder.build(), callback);
    }

    // --- 【核心修改】 ---
    /**
     * 封装一个带 Token 的 POST 请求方法
     * @param context   上下文
     * @param url       请求URL
     * @param jsonBody  作为请求体的 JSON 字符串
     * @param callback  回调
     */
    public static void postWithToken(Context context, String url, String jsonBody, HttpCallback callback) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("user_info", Context.MODE_PRIVATE);
        String token = sharedPreferences.getString("token", null);

        // 创建请求体
        RequestBody body = RequestBody.create(jsonBody, JSON);

        // 构建请求
        Request.Builder requestBuilder = new Request.Builder()
                .url(url)
                .post(body); // 指定这是一个 POST 请求

        if (token != null && !token.isEmpty()) {
            requestBuilder.header("Authorization", "Bearer "+token); // 直接使用存储的token
        }

        // 执行请求
        execute(requestBuilder.build(), callback);
    }
    // --- 【核心修改结束】 ---


    // 5. 统一执行请求和处理回调 (保持不变)
    private static void execute(Request request, HttpCallback callback) {
        getClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                Log.e("HttpUtils", "Request Failed: " + request.url(), e);
                mainHandler.post(() -> callback.onFailure(e));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                try (ResponseBody body = response.body()) {
                    String result = (body != null) ? body.string() : "";
                    if (response.isSuccessful()) {
                        Log.d("HttpUtils", "Request Success: " + request.url() + "\nResponse: " + result);
                        mainHandler.post(() -> callback.onSuccess(result));
                    } else {
                        Log.e("HttpUtils", "Request Error: " + response.code() + " for " + request.url() + "\nResponse: " + result);
                        IOException e = new IOException("Request failed with code: " + response.code() + ", message: " + response.message());
                        mainHandler.post(() -> callback.onFailure(e));
                    }
                } catch (IOException e) {
                    Log.e("HttpUtils", "Response parsing failed for " + request.url(), e);
                    mainHandler.post(() -> callback.onFailure(e));
                }
            }
        });
    }
}
