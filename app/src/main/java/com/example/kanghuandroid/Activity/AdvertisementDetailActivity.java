package com.example.kanghuandroid.Activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.kanghuandroid.R;

public class AdvertisementDetailActivity extends AppCompatActivity {

    private ImageView adImage;
    private TextView adTitle, adDescription;
    private Button btnAction;

    // 示例广告数据
    private int[] images = {R.drawable.banner1, R.drawable.banner2, R.drawable.banner3};
    private String[] titles = {
            "中医康复特惠课程",
            "运动康复全新上线",
            "言语康复大师班"
    };
    private String[] descriptions = {
            "掌握中医康复技巧，限时优惠，提升健康管理能力！",
            "专业运动康复训练，科学恢复您的体能与健康！",
            "权威言语康复课程，改善表达与沟通能力，名额有限！"
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_advertisement_detail);

        adImage = findViewById(R.id.adImage);
        adTitle = findViewById(R.id.adTitle);
        adDescription = findViewById(R.id.adDescription);
        btnAction = findViewById(R.id.btnAction);

        // 获取点击传递的广告 ID
        int adId = getIntent().getIntExtra("course_id", 0);

        // 设置广告内容
        adImage.setImageResource(images[adId]);
        adTitle.setText(titles[adId]);
        adDescription.setText(descriptions[adId]);

        // 按钮点击事件
        btnAction.setOnClickListener(v -> {
            Toast.makeText(AdvertisementDetailActivity.this, "跳转到广告详情页: " + titles[adId], Toast.LENGTH_SHORT).show();
            // TODO: 这里可以跳转到购买页或官网
        });
    }
}
