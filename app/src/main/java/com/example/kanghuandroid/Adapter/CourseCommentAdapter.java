package com.example.kanghuandroid.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kanghuandroid.R;


import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CourseCommentAdapter extends RecyclerView.Adapter<CourseCommentAdapter.ViewHolder> {

    private Context context;
//    private List<CourseCommentDTO> commentList;

    public CourseCommentAdapter(Context context/*, List<CourseCommentDTO> commentList*/) {
        this.context = context;
//        this.commentList = commentList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_course_comment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
//        CourseCommentDTO comment = commentList.get(position);
//
//        holder.tvContent.setText(comment.getContent());
//        holder.ratingBar.setRating(comment.getRating());
//        holder.tvTime.setText(formatTime(comment.getCreateTime()));
//        holder.tvUsername.setText("用户ID: " + comment.getUserId());
    }

    @Override
    public int getItemCount() {
//        return commentList.size();
        return 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvUsername, tvContent, tvTime;
        RatingBar ratingBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            tvContent = itemView.findViewById(R.id.tvContent);
            tvTime = itemView.findViewById(R.id.tvTime);
            ratingBar = itemView.findViewById(R.id.ratingBar);
        }
    }

    // ===== 时间格式化方法 =====
    private String formatTime(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}
