package com.example.kanghuandroid.Fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.example.kanghuandroid.App;
import com.example.kanghuandroid.R;
import com.example.kanghuandroid.model.entity.Issue;
import com.example.kanghuandroid.utils.HttpUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FeedbackFragment extends Fragment {

    private static final String TAG = "FeedbackFragment";
    private RecyclerView recyclerView;
    private FeedbackAdapter adapter;
    private final List<Issue> issueList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_feedback, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. 绑定视图
        recyclerView = view.findViewById(R.id.recycler_view_feedback);
        FloatingActionButton fab = view.findViewById(R.id.fab_add_feedback);

        // 2. 设置RecyclerView
        setupRecyclerView();

        // 3. 设置FAB点击事件
        fab.setOnClickListener(v -> showPostFeedbackDialog());

        // 4. 从服务器获取数据
        fetchFeedbackData();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FeedbackAdapter(issueList);
        recyclerView.setAdapter(adapter);
    }

    /**
     * 从服务器获取问题反馈列表
     */
    private void fetchFeedbackData() {
        HttpUtils.getWithToken(requireContext(), App.BASE_URL + "/issues", new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        issueList.clear();
                        JsonArray jsonArray = App.gson.fromJson(response, JsonArray.class);
                        for (JsonElement element : jsonArray) {
                            issueList.add(App.gson.fromJson(element, Issue.class));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing feedback data", e);
                        Toast.makeText(getContext(), "数据解析失败", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onFailure(IOException e) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    Log.e(TAG, "Failed to fetch feedback data", e);
                    Toast.makeText(getContext(), "加载反馈列表失败", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    /**
     * 显示发表问题的对话框
     */
    private void showPostFeedbackDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("发表你的问题");

        final EditText input = new EditText(getContext());
        input.setHint("请在此输入问题内容...");
        builder.setView(input);

        builder.setPositiveButton("发表", (dialog, which) -> {
            String issueContent = input.getText().toString().trim();
            if (!issueContent.isEmpty()) {
                postFeedback(issueContent);
            } else {
                Toast.makeText(getContext(), "内容不能为空", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("取消", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    /**
     * 将新问题提交到服务器
     * @param content 问题内容
     */
    private void postFeedback(String content) {
        JsonObject body = new JsonObject();
        // 假设App类中有一个方法可以获取当前用户的ID
        body.addProperty("userId", App.getUserId());
        body.addProperty("issue", content);

        HttpUtils.postWithToken(requireContext(), App.BASE_URL + "/issues", body.toString(), new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), "发表成功！", Toast.LENGTH_SHORT).show();
                    // 发表成功后，立即刷新列表
                    fetchFeedbackData();
                });
            }

            @Override
            public void onFailure(IOException e) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    Log.e(TAG, "Failed to post feedback", e);
                    Toast.makeText(getContext(), "发表失败，请稍后重试", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    /**
     * RecyclerView的适配器
     */
    private static class FeedbackAdapter extends BaseQuickAdapter<Issue, BaseViewHolder> {
        public FeedbackAdapter(List<Issue> data) {
            super(R.layout.item_feedback, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolder holder, Issue issue) {
            holder.setText(R.id.tv_feedback_content, issue.getIssue());
        }
    }
    // 假设App类中存在一个静态方法来获取用户ID
    // 如果没有，你需要根据你的项目实际情况来实现它
    // public static Long getUserId() { ... }
}
