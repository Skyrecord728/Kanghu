package com.example.kanghuandroid.Activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kanghuandroid.R;
import com.example.kanghuandroid.db.UserDAO;

public class RegisterActivity extends AppCompatActivity {

    EditText etUser, etPass, etConfirmPass;
    Button btnRegister, btnGoLogin;

    UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        etConfirmPass = findViewById(R.id.etConfirmPass);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoLogin = findViewById(R.id.btnGoLogin);

        userDAO = new UserDAO(this);

        btnRegister.setOnClickListener(v -> {
            String username = etUser.getText().toString();
            String password = etPass.getText().toString();
            String confirm = etConfirmPass.getText().toString();

            if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "请填写完整", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 6) {
                Toast.makeText(this, "密码至少 6 位", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!password.equals(confirm)) {
                Toast.makeText(this, "两次密码不一致", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userDAO.exists(username)) {
                Toast.makeText(this, "账号已存在", Toast.LENGTH_SHORT).show();
                return;
            }

            if (userDAO.register(username, password)) {
                Toast.makeText(this, "注册成功", Toast.LENGTH_SHORT).show();
                finish(); // 返回登录界面
            } else {
                Toast.makeText(this, "注册失败", Toast.LENGTH_SHORT).show();
            }
        });

        btnGoLogin.setOnClickListener(v -> finish());
    }
}
