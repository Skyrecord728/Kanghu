package com.example.kanghuandroid.Activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.kanghuandroid.R;
import com.example.kanghuandroid.db.UserDAO;

public class LoginActivity extends AppCompatActivity {

    EditText etUser, etPass;
    Button btnLogin, btnGoRegister;
    CheckBox cbRemember;

    UserDAO dao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);
        cbRemember = findViewById(R.id.cbRemember);

        dao = new UserDAO(this);

        loadRemembered();

        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );

        btnLogin.setOnClickListener(v -> {
            String user = etUser.getText().toString();
            String pass = etPass.getText().toString();

            if (dao.login(user, pass)) {
                saveRemembered(user, pass);

                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("username", user);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "账号或密码错误", Toast.LENGTH_SHORT).show();
            }
        });
    }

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

    private void loadRemembered() {
        SharedPreferences sp = getSharedPreferences("login", MODE_PRIVATE);
        if (sp.getBoolean("remember", false)) {
            etUser.setText(sp.getString("user", ""));
            etPass.setText(sp.getString("pass", ""));
            cbRemember.setChecked(true);
        }
    }
}
