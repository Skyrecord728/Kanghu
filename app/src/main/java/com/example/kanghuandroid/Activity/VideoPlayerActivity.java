package com.example.kanghuandroid.Activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.MediaController;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.kanghuandroid.R;

public class VideoPlayerActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "StudyPrefs";
    public static final String KEY_TOTAL_STUDY_SECONDS = "totalStudySeconds";

    private VideoView videoView;
    private ProgressBar progressBar;

    private long startTimeMillis = 0;
    private long accumulatedWatchedTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);

        videoView = findViewById(R.id.video_view);
        progressBar = findViewById(R.id.progress_bar_video);
        Toolbar toolbar = findViewById(R.id.toolbar_video);

        String videoUrl = getIntent().getStringExtra("video_url");
        String videoTitle = getIntent().getStringExtra("video_title");

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(videoTitle != null ? videoTitle : "视频播放");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        if (videoUrl == null || videoUrl.isEmpty()) {
            Toast.makeText(this, "无效的视频地址", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        setupVideoPlayer(videoUrl);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 记录进入前台的时间点
        startTimeMillis = System.currentTimeMillis();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 计算本次观看时长并累加
        if (startTimeMillis > 0) {
            accumulatedWatchedTime += (System.currentTimeMillis() - startTimeMillis);
        }
        // 保存累计时长
        saveTotalStudyTime();
    }

    private void setupVideoPlayer(String videoUrl) {
        progressBar.setVisibility(View.VISIBLE);
        MediaController mediaController = new MediaController(this);
        mediaController.setAnchorView(videoView);
        videoView.setMediaController(mediaController);
        Uri videoUri = Uri.parse(videoUrl);
        videoView.setVideoURI(videoUri);

        videoView.setOnPreparedListener(mp -> {
            progressBar.setVisibility(View.GONE);
            videoView.start();
        });

        videoView.setOnErrorListener((mp, what, extra) -> {
            progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "视频播放失败", Toast.LENGTH_LONG).show();
            return true;
        });
    }

    /**
     * 保存总学习时长到 SharedPreferences
     */
    private void saveTotalStudyTime() {
        if (accumulatedWatchedTime <= 0) return;

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        // 1. 读取已经存储的总时长
        long currentTotalSeconds = prefs.getLong(KEY_TOTAL_STUDY_SECONDS, 0);
        // 2. 加上本次观看的时长 (毫秒转秒)
        long newTotalSeconds = currentTotalSeconds + (accumulatedWatchedTime / 1000);
        // 3. 保存新的总时长
        prefs.edit().putLong(KEY_TOTAL_STUDY_SECONDS, newTotalSeconds).apply();
        // 4. 重置本次计时器，避免重复累加
        accumulatedWatchedTime = 0;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
