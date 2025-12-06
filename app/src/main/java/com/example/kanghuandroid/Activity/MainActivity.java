package com.example.kanghuandroid.Activity;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.kanghuandroid.Fragment.FragmentDiscover;
import com.example.kanghuandroid.Fragment.FragmentHome;
import com.example.kanghuandroid.Fragment.FragmentMine;
import com.example.kanghuandroid.Fragment.FragmentStudy;
import com.example.kanghuandroid.R;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * MainActivity: 管理 BottomNavigation + Fragment 切换（避免在 switch 中使用 R.id 导致的 "constant expression required" 问题）
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    public static String LOGIN_USER = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // 确保 activity_main.xml 在 res/layout 中存在
        LOGIN_USER = getIntent().getStringExtra("username");
        bottomNav = findViewById(R.id.bottom_nav); // 确保 BottomNavigationView id 是 bottom_nav
        // 首次启动默认显示首页
        if (savedInstanceState == null) {
            replaceFragment(new FragmentHome());
            // 下面同步设置 bottomNav 的选中项（如果需要）
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(R.id.nav_home);
            }
        }

        // 使用 OnItemSelectedListener（替代已弃用的 setOnNavigationItemSelectedListener）
        if (bottomNav != null) {
            bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull android.view.MenuItem item) {
                    int id = item.getItemId();
                    // 使用 if/else 避免 switch 上的常量表达式问题
                    if (id == R.id.nav_home) {
                        replaceFragment(new FragmentHome());
                        return true;
                    } else if (id == R.id.nav_study) {
                        replaceFragment(new FragmentStudy());
                        return true;
                    } else if (id == R.id.nav_discover) {
                        replaceFragment(new FragmentDiscover());
                        return true;
                    } else if (id == R.id.nav_mine) {
                        replaceFragment(new FragmentMine());
                        return true;
                    }
                    return false;
                }
            });
        }
    }

    /**
     * 简单的 fragment 替换方法
     */
    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment) // 确保 activity_main.xml 有 id 为 container 的 FrameLayout
                .commit();
    }
}
