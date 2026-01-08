package com.example.kanghuandroid.Activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.kanghuandroid.R;

public class ArticleDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_detail);

        // 获取从列表页传递的数据
        String title = getIntent().getStringExtra("article_title");
        String author = getIntent().getStringExtra("article_author");
        String date = getIntent().getStringExtra("article_date");

        // 绑定视图
        TextView tvTitle = findViewById(R.id.tv_detail_title);
        TextView tvAuthorTime = findViewById(R.id.tv_detail_author_time);
        TextView tvContent = findViewById(R.id.tv_detail_content); // 模拟正文
        EditText etCommentInput = findViewById(R.id.et_comment_input);
        Button btnSendComment = findViewById(R.id.btn_send_comment);

        // 设置数据
        tvTitle.setText(title);
        tvAuthorTime.setText(author + " · " + date);
        // 模拟长正文用于测试滚动
//        tvContent.setText(getString(R.string.large_text_placeholder));

        // 设置评论发送按钮的点击事件
        btnSendComment.setOnClickListener(v -> {
            String comment = etCommentInput.getText().toString().trim();
            if (comment.isEmpty()) {
                Toast.makeText(this, "评论内容不能为空", Toast.LENGTH_SHORT).show();
            } else {
                // TODO: 在这里处理真实的评论发送逻辑（例如，发送到服务器，然后刷新评论列表）
                Toast.makeText(this, "评论发送成功: " + comment, Toast.LENGTH_SHORT).show();
                etCommentInput.setText(""); // 清空输入框
                // 刷新评论列表...
            }
        });
    }
}
