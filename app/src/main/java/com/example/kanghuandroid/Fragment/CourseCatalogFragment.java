package com.example.kanghuandroid.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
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
import com.example.kanghuandroid.App;
import com.example.kanghuandroid.R;
import com.example.kanghuandroid.Activity.VideoPlayerActivity;
import com.example.kanghuandroid.model.Chapter;
import com.example.kanghuandroid.model.vo.CourseVO;
import com.example.kanghuandroid.utils.HttpUtils;
import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.util.List;

public class CourseCatalogFragment extends Fragment {

    private static final String TAG = "CourseCatalogFragment";
    private final Long courseId;

    public CourseCatalogFragment(Long id) {
        this.courseId = id;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_course_catalog, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_view_catalog);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        if (courseId == null || courseId <= 0) {
            Log.e(TAG, "Invalid course ID provided.");
            Toast.makeText(getContext(), "无法加载课程目录", Toast.LENGTH_SHORT).show();
            return;
        }

        HttpUtils.getWithToken(getContext(), App.BASE_URL + "courses/" + courseId, new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return; // Fragment is not attached
                getActivity().runOnUiThread(() -> {
                    try {
                        CourseVO courseVO = App.gson.fromJson(response, CourseVO.class);
                        if (courseVO == null || courseVO.getChapters() == null) {
                             Log.e(TAG, "Parsed CourseVO or chapters list is null.");
                             Toast.makeText(getContext(), "课程目录为空", Toast.LENGTH_SHORT).show();
                             return;
                        }

                        List<Chapter> chapters = courseVO.getChapters();

                        CatalogAdapter adapter = new CatalogAdapter(chapters);
                        recyclerView.setAdapter(adapter);

                        adapter.setOnItemClickListener((adapterInstance, itemView, position) -> {
                            Chapter chapter = (Chapter) adapterInstance.getItem(position);
                            if (chapter == null) return;

                            if (chapter.getVideoUrl() == null || chapter.getVideoUrl().isEmpty()) {
                                Log.w(TAG, "Video URL is missing for chapter: " + chapter.getTitle());
                                Toast.makeText(getContext(), "该章节暂无视频", Toast.LENGTH_SHORT).show();
                                return;
                            }

                            Intent intent = new Intent(getContext(), VideoPlayerActivity.class);
                            intent.putExtra("video_title", chapter.getTitle());
                            intent.putExtra("video_url", chapter.getVideoUrl());
                            startActivity(intent);
                        });

                    } catch (JsonSyntaxException e) {
                        Log.e(TAG, "JSON parsing error", e);
                        Toast.makeText(getContext(), "数据解析失败", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onFailure(IOException e) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    Log.e(TAG, "Failed to fetch course catalog", e);
                    Toast.makeText(getContext(), "网络请求失败", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    // Adapter for the chapter list, now using Chapter objects
    private static class CatalogAdapter extends BaseQuickAdapter<Chapter, BaseViewHolder> {
        public CatalogAdapter(List<Chapter> data) {
            super(R.layout.item_chapter, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolder holder, Chapter chapter) {
            holder.setText(R.id.tv_chapter_title, chapter.getTitle());
        }
    }
}
