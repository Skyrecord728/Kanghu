package com.example.kanghuandroid.Activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kanghuandroid.App;
import com.example.kanghuandroid.R;


import java.io.IOException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUser, etPass, etConfirmPass;
    private Button btnRegister, btnGoLogin;

    private static final MediaType JSON
            = MediaType.parse("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        SharedPreferences preferences =
                getSharedPreferences("login", Context.MODE_PRIVATE);
        SharedPreferences.Editor edit = preferences.edit();

        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        etConfirmPass = findViewById(R.id.etConfirmPass);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoLogin = findViewById(R.id.btnGoLogin);

        btnRegister.setOnClickListener(v -> {

            String username = etUser.getText().toString().trim();
            String password = etPass.getText().toString().trim();
            String confirm = etConfirmPass.getText().toString().trim();

            /* ================= 前端校验（重点） ================= */

            if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "账号或密码不能为空", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(this, "密码长度不能小于6位", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.matches("^[a-zA-Z0-9_]{6,18}$")) {
                Toast.makeText(this, "密码需包含字母和数字（6-18位）", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirm)) {
                Toast.makeText(this, "两次输入的密码不一致", Toast.LENGTH_SHORT).show();
                return;
            }

            /* ================= 网络请求 ================= */

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build();

            String json = App.gson.toJson(Map.of("username",username,"password", password,"confirmPassword", confirm));

            RequestBody body = RequestBody.create(json, JSON);

            Request request = new Request.Builder()
                    .url(App.BASE_URL + "/auth/register")
                    .post(body)
                    .build();

            Handler handler = new Handler(Looper.getMainLooper());

            client.newCall(request).enqueue(new Callback() {

                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    e.printStackTrace();
                    handler.post(() ->
                            Toast.makeText(RegisterActivity.this,
                                    "网络连接失败", Toast.LENGTH_SHORT).show()
                    );
                }

                @Override
                public void onResponse(@NonNull Call call,
                                       @NonNull Response response) throws IOException {

                    String result = response.body().string();
                    if (response.isSuccessful()) {
                        runOnUiThread(()->{

                            SharedPreferences preferences = getSharedPreferences("user_info",MODE_PRIVATE);
                            SharedPreferences.Editor editor = preferences.edit();
                            editor.putString("token", result);
                            editor.apply();
                            App.setToken(result);
                            Toast.makeText(RegisterActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        });
                    }else {
                        runOnUiThread(()->{

                            Toast.makeText(RegisterActivity.this, "账号或密码错误", Toast.LENGTH_SHORT).show();
                        });
                    }
                }
            });
        });

        btnGoLogin.setOnClickListener(v -> finish());
    }
}
