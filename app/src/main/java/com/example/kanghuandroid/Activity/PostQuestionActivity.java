package com.example.kanghuandroid.Activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kanghuandroid.App;
import com.example.kanghuandroid.utils.HttpUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.example.kanghuandroid.R;

// 假设我们有一个图片选择的适配器，这里先定义一个简单的占位
// import com.example.kanghuandroid.Adapter.ImagePickerAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PostQuestionActivity extends AppCompatActivity {

    private EditText etQuestionContent;
    // private ImagePickerAdapter imageAdapter;
    // private List<Uri> selectedImages = new ArrayList<>(); // 用于存储选中的图片URI

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 加载你在问题中提供的布局文件
        setContentView(R.layout.activity_post_question);

        // 1. 绑定视图
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        Button btnPost = findViewById(R.id.btn_post);
        etQuestionContent = findViewById(R.id.et_question_content);
        RecyclerView recyclerViewImages = findViewById(R.id.recycler_view_images);

        // 2. 设置Toolbar的关闭按钮事件
        toolbar.setNavigationOnClickListener(v -> {
            // 点击关闭图标时，结束当前Activity，返回上一页
            finish();
        });

        // 3. 设置发布按钮的点击事件
        btnPost.setOnClickListener(v -> {
            String questionText = etQuestionContent.getText().toString().trim();
            if (questionText.isEmpty()) {
                Toast.makeText(this, "问题内容不能为空！", Toast.LENGTH_SHORT).show();
            } else {
                // TODO: 在这里处理发布逻辑
                // 1. 上传问题文本 (questionText)
                // 2. 上传选中的图片 (selectedImages)
                // 3. 成功后，可以设置一个结果，让上一个页面刷新

                String json = App.gson.toJson(Map.of("issue", questionText));

                HttpUtils.postWithToken(getApplicationContext(), App.BASE_URL+"/issues",json,response -> {

                    Toast.makeText(this, "发布成功！", Toast.LENGTH_SHORT).show();
                    finish(); // 发布成功后关闭页面
                });

            }
        });

        // 4. 设置图片选择的RecyclerView
        // 每行显示3张图片
        recyclerViewImages.setLayoutManager(new GridLayoutManager(this, 3));
        // TODO: 初始化并设置图片选择的适配器
        // imageAdapter = new ImagePickerAdapter(this, selectedImages);
        // recyclerViewImages.setAdapter(imageAdapter);
        // 适配器内部需要处理点击“+”号启动相册的逻辑
        Toast.makeText(this, "图片选择功能待实现", Toast.LENGTH_LONG).show();
    }
}
