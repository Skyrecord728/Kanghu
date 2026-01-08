package com.example.kanghuandroid.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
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

public class LoginActivity extends AppCompatActivity {

    private EditText etUser, etPass;
    private Button btnLogin, btnGoRegister;
    private CheckBox cbRemember;

    private static final MediaType JSON
            = MediaType.parse("application/json; charset=utf-8");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        SharedPreferences sharedPreferences = getSharedPreferences("user_info",MODE_PRIVATE);
        String token = sharedPreferences.getString("token", null);
        if (token != null) {
            App.setToken(token);
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
        }
        // 绑定控件
        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);
        cbRemember = findViewById(R.id.cbRemember);

        // 读取记住的账号密码
        loadRemembered();

        // 去注册
        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );

        // 登录
        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String user = etUser.getText().toString().trim();
        String pass = etPass.getText().toString().trim();

        if (user.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "账号或密码不能为空", Toast.LENGTH_SHORT).show();
            return;
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        // 构造 JSON 请求体
        String json = App.gson.toJson(Map.of("username",user,"password", pass));


        RequestBody body = RequestBody.create(json, JSON);

        Request request = new Request.Builder()
                .url(App.BASE_URL + "/auth/login")
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(LoginActivity.this, "网络连接失败", Toast.LENGTH_SHORT).show()
                );
            }

            // ... 在 LoginActivity.java 的 onResponse 方法中 ...
            // ... 在 LoginActivity.java 的 onResponse 方法中 ...
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String result = response.body().string();
                // 【修复】使用正确的 android.util.Log
                android.util.Log.d("LOGIN_RESULT", result);

                if (response.isSuccessful()) {
                    try {
                        // 使用 Gson 将 JSON 字符串解析为 UserVO 对象
                        // 这里的 UserVO 应该与你服务器返回的 data 结构匹配
                        // 【关键步骤】从解析出的对象中获取真实信息
                        // 假设 token 是在 header 中，或者包含在其他字段里，这里以 userVO.getToken() 为例
                        // 如果你的 token 就是整个响应体，请酌情调整
                        // final String token = userVO.getToken();
                        final String token = result; // 暂时沿用旧逻辑，但强烈建议从具体字段获取

                        runOnUiThread(()->{
                            // 保存 Token
                            SharedPreferences preferences = getSharedPreferences("user_info",MODE_PRIVATE);
                            SharedPreferences.Editor editor = preferences.edit();
                            editor.putString("token", token);
                            editor.apply();
                            App.setToken(token);

                            // 【调用新方法】保存用户ID和用户名

                            // 如果用户勾选了“记住密码”，则保存
                            saveRemembered(user, pass);

                            Toast.makeText(LoginActivity.this, "登录成功", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        });

                    } catch (Exception e) {
                        // 【修复】使用正确的 android.util.Log
                        android.util.Log.e("LOGIN_PARSE_ERROR", "解析登录响应失败", e);
                        runOnUiThread(()-> Toast.makeText(LoginActivity.this, "登录失败，响应格式错误", Toast.LENGTH_SHORT).show());
                    }

                } else {
                    runOnUiThread(()-> Toast.makeText(LoginActivity.this, "账号或密码错误", Toast.LENGTH_SHORT).show());
                }
            }

        });
    }

    /**
     * 保存记住的账号密码
     */
    private void saveRemembered(String u, String p) {
        SharedPreferences sp = getSharedPreferences("login", MODE_PRIVATE);
        SharedPreferences.Editor ed = sp.edit();
        if (cbRemember.isChecked()) {
            ed.putString("user", u);
            ed.putString("pass", p);
            ed.putBoolean("remember", true);
        } else {
            ed.clear();
        }
        ed.apply();
    }

    /**
     * 读取记住的账号密码
     */
    private void loadRemembered() {
        SharedPreferences sp = getSharedPreferences("login", MODE_PRIVATE);
        if (sp.getBoolean("remember", false)) {
            etUser.setText(sp.getString("user", ""));
            etPass.setText(sp.getString("pass", ""));
            cbRemember.setChecked(true);
        }
    }
}
