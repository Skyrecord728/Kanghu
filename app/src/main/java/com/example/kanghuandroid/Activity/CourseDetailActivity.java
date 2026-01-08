package com.example.kanghuandroid.Activity;


import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide; // 引入 Glide
import com.example.kanghuandroid.App;
import com.example.kanghuandroid.R;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.kanghuandroid.Fragment.CourseCatalogFragment;
import com.example.kanghuandroid.Fragment.CourseEvaluationFragment;
import com.example.kanghuandroid.Fragment.CourseIntroFragment;
import com.example.kanghuandroid.Fragment.CourseTrainingFragment;
import com.example.kanghuandroid.model.vo.CourseVO;
import com.example.kanghuandroid.utils.HttpUtils;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class CourseDetailActivity extends AppCompatActivity {

    public static final String ENTRY_POINT_STUDY = "study";
    public static final String ENTRY_POINT_BROWSE = "browse";

    private Long id;
    private String entryPoint; // 用于区分入口

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. 获取所有传递的数据，包括入口标识和封面URL
        Intent intent = getIntent();
        id = intent.getLongExtra("id", 1);

        HttpUtils.getWithToken(getApplicationContext(), App.BASE_URL + "/courses/" + id, new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                // --- 成功回调：将你之前的 Lambda 代码全部移到这里 ---
                try {
                    CourseVO courseVO = App.gson.fromJson(response, CourseVO.class);
                    if (courseVO == null) {
                        // 处理JSON解析失败或返回数据为空的情况
                        Log.e("CourseDetail", "Failed to parse course data or data is null.");
                        // 可以在这里给用户一个提示
                        // Toast.makeText(CourseDetailActivity.this, "加载课程信息失败", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String courseName = courseVO.getName();
                    String coverUrl = courseVO.getCoverUrl();
                    String teacherName = courseVO.getTeacher();
                    String courseDesc = courseVO.getDescription();

                    // 2. 根据入口，动态加载不同的布局
                    // 注意：UI操作必须在主线程执行，HttpUtils已经帮你处理了线程切换，所以这里是安全的
                    if (ENTRY_POINT_STUDY.equals(entryPoint)) {
                        setContentView(R.layout.activity_course_detail); // 加载“学习中”布局
                    } else {
                        // 默认为“浏览”布局
                        setContentView(R.layout.activity_course_intro); // 加载“简介”布局
                    }

                    // 3. 初始化通用的UI组件
                    Toolbar toolbar = findViewById(R.id.toolbar);
                    setSupportActionBar(toolbar);
                    if (getSupportActionBar() != null) {
                        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                    }
                    toolbar.setNavigationOnClickListener(v -> onBackPressed());

                    CollapsingToolbarLayout collapsingToolbar = findViewById(R.id.collapsing_toolbar);
                    collapsingToolbar.setTitle(courseName);

                    ImageView ivCover = findViewById(R.id.iv_course_cover);
                    Log.d("GlideDebug", "即将加载的图片URL是: " + coverUrl);
                    Glide.with(CourseDetailActivity.this) // 在Activity中使用 this 即可
                            .load(coverUrl)
                            .placeholder(R.drawable.gradient_blue_purple)
                            .error(R.drawable.ic_close)
                            .into(ivCover);

                    TextView tvCourseName = findViewById(R.id.tv_course_name);
                    tvCourseName.setText(courseName);

                    // 4. 设置 ViewPager2 和 TabLayout
                    ViewPager2 viewPager = findViewById(R.id.view_pager);
                    TabLayout tabLayout = findViewById(R.id.tab_layout);

                    CourseDetailPagerAdapter adapter = new CourseDetailPagerAdapter(CourseDetailActivity.this, entryPoint, teacherName, courseDesc);
                    viewPager.setAdapter(adapter);

                    new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
                        tab.setText(adapter.getPageTitle(position));
                    }).attach();

                    // 5. 如果是从“学习”页进入，额外初始化UI
                    if (ENTRY_POINT_STUDY.equals(entryPoint)) {
                        TextView tvTeacher = findViewById(R.id.tv_teacher_name);
                        tvTeacher.setText("授课老师: " + teacherName);
                        ProgressBar progressBar = findViewById(R.id.progress_bar_course);
                        progressBar.setProgress(30);
                    }
                } catch (Exception e) {
                    Log.e("CourseDetail", "Error processing course data in onSuccess", e);
                }
            }

            @Override
            public void onFailure(java.io.IOException e) {
                // --- 失败回调：处理网络请求失败的情况 ---
                Log.e("CourseDetail", "Failed to fetch course details from network", e);
                // 你可以在这里给用户一个友好的提示，比如弹出一个 Toast
                // runOnUiThread(() -> Toast.makeText(CourseDetailActivity.this, "加载失败，请检查网络连接", Toast.LENGTH_SHORT).show());
            }
        });


    }

    // ViewPager2 的适配器，现在也需要知道入口点
    private class CourseDetailPagerAdapter extends FragmentStateAdapter {
        private final String entryPoint;
        private final List<String> titles = new ArrayList<>();
        private final List<Fragment> fragments = new ArrayList<>();

        public CourseDetailPagerAdapter(@NonNull FragmentActivity fragmentActivity, String entry, String teacher, String desc) {
            super(fragmentActivity);
            this.entryPoint = entry;
            setupFragmentsAndTitles(teacher, desc);
        }

        private void setupFragmentsAndTitles(String teacher, String desc) {
            if (ENTRY_POINT_STUDY.equals(entryPoint)) {
                // “学习”入口的标签页
                titles.add("目录");
                titles.add("线下实训");
                titles.add("评价");
                fragments.add(new CourseCatalogFragment(id));
                fragments.add(new CourseTrainingFragment());
                fragments.add(new CourseEvaluationFragment(id));
            } else {
                // “浏览”入口的标签页
                titles.add("简介");
                titles.add("目录");
                titles.add("评价");
                // 使用 newInstance 传递参数给简介Fragment
                fragments.add(CourseIntroFragment.newInstance(teacher, desc));
                fragments.add(new CourseCatalogFragment(id));
                fragments.add(new CourseEvaluationFragment(id));
            }
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return fragments.get(position);
        }

        @Override
        public int getItemCount() {
            return fragments.size();
        }

        public CharSequence getPageTitle(int position) {
            return titles.get(position);
        }
    }
}
