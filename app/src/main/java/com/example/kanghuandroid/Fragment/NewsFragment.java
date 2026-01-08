package com.example.kanghuandroid.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.example.kanghuandroid.Activity.ArticleDetailActivity;
import com.example.kanghuandroid.App;
import com.example.kanghuandroid.R;
import com.example.kanghuandroid.model.Info;
import com.example.kanghuandroid.utils.HttpUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NewsFragment extends Fragment {

    // 临时的文章数据模型
    public static class Article {
        public String title;
        public String author;
        public String date;
        public Article(String title, String author, String date) {
            this.title = title; this.author = author; this.date = date;
        }
    }

    private ArticleAdapter adapter;
    private List<Article> allArticles = new ArrayList<>(); // 存储所有资讯的原始列表

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_news, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. 绑定视图
        EditText etSearch = view.findViewById(R.id.et_news_search);
        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_news);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        HttpUtils.getWithToken(getContext(), App.BASE_URL + "/info/list", new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                // --- 成功回调：将你之前的 Lambda 代码全部移到这里 ---
                try {
                    allArticles.clear(); // 在填充新数据前，先清空旧数据
                    List<Info> infoList = App.gson.fromJson(response, new com.google.gson.reflect.TypeToken<List<Info>>() {}.getType());

                    if (infoList != null) {
                        for (Info info : infoList) {
                            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd, HH:mm");
                            // 假设 author 暂时为空
                            allArticles.add(new Article(info.getTitle(), "", dateFormat.format(info.getDateTime())));
                        }
                    }

                    // 3. 设置适配器
                    if (adapter == null) {
                        // 初始时，适配器的数据为空列表，之后通过搜索结果动态填充
                        adapter = new ArticleAdapter(new ArrayList<>());
                        recyclerView.setAdapter(adapter);

                        // 4. 设置列表项点击事件
                        adapter.setOnItemClickListener((adapterInstance, itemView, position) -> {
                            Article article = adapter.getItem(position);
                            if (article == null) return;

                            Intent intent = new Intent(getContext(), ArticleDetailActivity.class);
                            intent.putExtra("article_title", article.title);
                            intent.putExtra("article_author", article.author);
                            intent.putExtra("article_date", article.date);
                            startActivity(intent);
                        });

                        // 5. 【核心】为搜索框添加文本变化监听器
                        etSearch.addTextChangedListener(new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                            @Override
                            public void onTextChanged(CharSequence s, int start, int before, int count) {}

                            @Override
                            public void afterTextChanged(Editable s) {
                                performSearch(s.toString());
                            }
                        });
                    }

                    // 默认显示所有文章
                    performSearch(etSearch.getText().toString());


                } catch (Exception e) {
                    android.util.Log.e("NewsFragment", "Error processing news data", e);
                }
            }

            @Override
            public void onFailure(java.io.IOException e) {
                // --- 失败回调：处理网络请求失败的情况 ---
                android.util.Log.e("NewsFragment", "Failed to fetch news list", e);
                // 你可以在这里给用户一个友好的提示，比如弹出一个 Toast
                // Toast.makeText(getContext(), "加载资讯失败，请检查网络连接", Toast.LENGTH_SHORT).show();
            }
        });

    }

    /**
     * 执行模糊搜索的核心方法
     * @param query 用户输入的搜索关键词
     */
    private void performSearch(String query) {
        // 将搜索关键词转换为小写，以进行不区分大小写的匹配
        String lowerCaseQuery = query.toLowerCase();

        if (lowerCaseQuery.isEmpty()) {
            // 如果搜索框为空，显示所有资讯
            adapter.setList(allArticles);
        } else {
            // 如果搜索框不为空，开始过滤
            List<Article> filteredList = new ArrayList<>();
            for (Article article : allArticles) {
                // 检查文章标题或作者是否包含搜索关键词
                if (article.title.toLowerCase().contains(lowerCaseQuery) ||
                        article.author.toLowerCase().contains(lowerCaseQuery)) {
                    filteredList.add(article);
                }
            }
            // 更新适配器的数据为过滤后的结果
            adapter.setList(filteredList);
        }
    }

    // ArticleAdapter 内部类保持不变
    private static class ArticleAdapter extends BaseQuickAdapter<Article, BaseViewHolder> {
        public ArticleAdapter(List<Article> data) {
            super(R.layout.item_article, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolder holder, Article article) {
            holder.setText(R.id.tv_article_title, article.title);
            holder.setText(R.id.tv_article_author_time, article.author + " · " + article.date);
            // TODO: 使用 Coil 或 Glide 加载封面图片
        }
    }
}
