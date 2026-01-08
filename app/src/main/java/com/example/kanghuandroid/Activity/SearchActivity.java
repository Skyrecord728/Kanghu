package com.example.kanghuandroid.Activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.example.kanghuandroid.App;
import com.example.kanghuandroid.R;
import com.example.kanghuandroid.model.vo.CourseVO;
import com.example.kanghuandroid.utils.HttpUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SearchActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "SearchPrefs";
    private static final String KEY_SEARCH_HISTORY = "searchHistory";

    private EditText etSearch;
    private RecyclerView recyclerViewResults;
    private ScrollView layoutSuggestions;
    private ChipGroup chipGroupHot, chipGroupHistory;
    private TextView tvClearHistory;

    private SearchAdapter searchAdapter;
    private List<String> searchHistory = new ArrayList<>();
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        bindViews();
        init();
        setupListeners();
    }

    private void bindViews() {
        etSearch = findViewById(R.id.etSearch);
        recyclerViewResults = findViewById(R.id.recyclerViewResults);
        layoutSuggestions = findViewById(R.id.layoutSuggestions);
        chipGroupHot = findViewById(R.id.chipGroupHot);
        chipGroupHistory = findViewById(R.id.chipGroupHistory);
        tvClearHistory = findViewById(R.id.tvClearHistory);
    }

    private void init() {
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        recyclerViewResults.setLayoutManager(new LinearLayoutManager(this));
        searchAdapter = new SearchAdapter(new ArrayList<>());
        recyclerViewResults.setAdapter(searchAdapter);

        loadHotSearches();
        loadSearchHistory();
        showSuggestions();
    }

    private void setupListeners() {
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(etSearch.getText().toString());
                return true;
            }
            return false;
        });

        tvClearHistory.setOnClickListener(v -> clearSearchHistory());

        searchAdapter.setOnItemClickListener((adapter, view, position) -> {
            CourseVO course = (CourseVO) adapter.getItem(position);
            if (course == null) return;
            Intent intent = new Intent(this, CourseDetailActivity.class);
            intent.putExtra("course_vo", (Serializable) course);
            startActivity(intent);
        });
    }

    private void loadHotSearches() {
        // In a real app, this would come from a server
        List<String> hotKeywords = Arrays.asList("心理学", "分子生物学");
        for (String keyword : hotKeywords) {
            Chip chip = new Chip(this);
            chip.setText(keyword);
            chip.setOnClickListener(v -> performSearch(keyword));
            chipGroupHot.addView(chip);
        }
    }

    private void loadSearchHistory() {
        Set<String> historySet = sharedPreferences.getStringSet(KEY_SEARCH_HISTORY, new HashSet<>());
        searchHistory = new ArrayList<>(historySet);
        Collections.reverse(searchHistory); // Show most recent first
        updateHistoryChips();
    }

    private void saveToHistory(String query) {
        if (query == null || query.trim().isEmpty()) return;

        searchHistory.remove(query);
        searchHistory.add(0, query);
        if (searchHistory.size() > 10) { // Keep only latest 10
            searchHistory = searchHistory.subList(0, 10);
        }

        Set<String> historySet = new HashSet<>(searchHistory);
        sharedPreferences.edit().putStringSet(KEY_SEARCH_HISTORY, historySet).apply();
        updateHistoryChips();
    }

    private void clearSearchHistory() {
        searchHistory.clear();
        sharedPreferences.edit().remove(KEY_SEARCH_HISTORY).apply();
        updateHistoryChips();
    }

    private void updateHistoryChips() {
        chipGroupHistory.removeAllViews();
        for (String query : searchHistory) {
            Chip chip = new Chip(this);
            chip.setText(query);
            chip.setOnClickListener(v -> performSearch(query));
            chipGroupHistory.addView(chip);
        }
    }

    private void performSearch(String query) {
        if (query == null || query.trim().isEmpty()) {
            Toast.makeText(this, "请输入搜索内容", Toast.LENGTH_SHORT).show();
            return;
        }

        etSearch.setText(query);
        etSearch.setSelection(query.length());
        saveToHistory(query);
        showResults();

        String url = App.BASE_URL + "/courses/search?query=" + query;
        HttpUtils.getWithToken(this, url, new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        Type listType = new TypeToken<ArrayList<CourseVO>>(){}.getType();
                        List<CourseVO> results = new Gson().fromJson(response, listType);
                        searchAdapter.setList(results);
                        if (results == null || results.isEmpty()) {
                            Toast.makeText(SearchActivity.this, "未找到相关课程", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(SearchActivity.this, "数据解析失败", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onFailure(IOException e) {
                runOnUiThread(() -> Toast.makeText(SearchActivity.this, "网络请求失败", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showSuggestions() {
        layoutSuggestions.setVisibility(View.VISIBLE);
        recyclerViewResults.setVisibility(View.GONE);
    }

    private void showResults() {
        layoutSuggestions.setVisibility(View.GONE);
        recyclerViewResults.setVisibility(View.VISIBLE);
    }

    private static class SearchAdapter extends BaseQuickAdapter<CourseVO, BaseViewHolder> {
        public SearchAdapter(List<CourseVO> data) {
            super(R.layout.item_course_search, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolder holder, CourseVO course) {
            holder.setText(R.id.tv_course_name, course.getName());
            holder.setText(R.id.tv_course_teacher, "教师: " + course.getTeacher());
            ImageView cover = holder.getView(R.id.iv_course_cover);
            Glide.with(getContext())
                 .load(course.getCoverUrl())
                 .placeholder(R.drawable.ic_launcher_background)
                 .error(R.drawable.ic_launcher_background)
                 .into(cover);
        }
    }
}
