package com.example.kanghuandroid.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.example.kanghuandroid.Activity.ArticleDetailActivity;
import com.example.kanghuandroid.Activity.PostQuestionActivity; // 1. 引入新的Activity
import com.example.kanghuandroid.App;
import com.example.kanghuandroid.R;
import com.example.kanghuandroid.model.Comment;
import com.example.kanghuandroid.model.entity.Issue;
import com.example.kanghuandroid.model.vo.UserVO;
import com.example.kanghuandroid.utils.HttpUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class QuestionFragment extends Fragment {

    // 临时的提问数据模型
    public static class Question {
        public String content;
        public String author;
        public List<Comment> commentCount;
        public Question(String content, String author, List<Comment> commentCount) {
            this.content = content; this.author = author; this.commentCount = commentCount;
        }
    }

    private QuestionAdapter adapter;
    private List<Question> allQuestions = new ArrayList<>(); // 存储所有问题

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_question, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 绑定视图
        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_questions);
        FloatingActionButton fab = view.findViewById(R.id.fab_add_question);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        HttpUtils.getWithToken(getContext(), App.BASE_URL + "/issues/list",response -> {
            List<Issue> issues = App.gson.fromJson(response, new com.google.gson.reflect.TypeToken<List<Issue>>() {}.getType());
            for (int i = 0; i < issues.size(); i++) {
                Issue issue = issues.get(i);

                int finalI = i;
                HttpUtils.getWithToken(getContext(),App.BASE_URL + "/users/"+issue.getUserId(), res->{
                    UserVO userVO = App.gson.fromJson(res, UserVO.class);

                    allQuestions.add(new Question(issue.getIssue(), userVO.getUsername(), issue.getComments()));
                    if (finalI == issues.size() - 1) {
                        getActivity().runOnUiThread(() -> {

                            adapter = new QuestionAdapter(allQuestions);
                            recyclerView.setAdapter(adapter);

                            // 设置问题卡片点击事件 (跳转到详情/评论页)
                            adapter.setOnItemClickListener((adapterInstance, itemView, position) -> {
                                Question question = (Question) adapterInstance.getItem(position);
                                if (question == null) return;
                                // 复用 ArticleDetailActivity，只需传递不同的数据
                                Intent intent = new Intent(getContext(), ArticleDetailActivity.class);
                                intent.putExtra("article_title", question.content); // 将问题内容作为标题
                                intent.putExtra("article_author", question.author);
                                intent.putExtra("article_date", "刚刚"); // 日期可以动态生成
                                startActivity(intent);
                            });

                            // 2. 【核心修改】为悬浮按钮设置新的点击事件
                            fab.setOnClickListener(v -> {
                                // 创建一个Intent来启动PostQuestionActivity
                                Intent intent = new Intent(getActivity(), PostQuestionActivity.class);
                                // 启动Activity
                                startActivity(intent);
                            });
                        });
                    }
                });
            }
        });
    }

    // 3. 【核心修改】删除了旧的 showPostQuestionDialog() 方法

    // 问题列表的适配器
    private static class QuestionAdapter extends BaseQuickAdapter<Question, BaseViewHolder> {
        public QuestionAdapter(List<Question> data) {
            super(R.layout.item_question, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolder holder, Question question) {
            holder.setText(R.id.tv_question_content, question.content);
            holder.setText(R.id.tv_question_author, "提问者: " + question.author);
            holder.setText(R.id.tv_question_comment_count, question.commentCount + " 条评论");
        }
    }
}
