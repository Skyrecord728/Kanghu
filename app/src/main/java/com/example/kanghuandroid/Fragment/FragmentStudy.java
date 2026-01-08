package com.example.kanghuandroid.Fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.example.kanghuandroid.Activity.CourseDetailActivity;
import com.example.kanghuandroid.Activity.VideoPlayerActivity;
import com.example.kanghuandroid.App;
import com.example.kanghuandroid.R;
import com.example.kanghuandroid.model.vo.CourseVO;
import com.example.kanghuandroid.utils.HttpUtils;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FragmentStudy extends Fragment {

    private static final String TAG = "FragmentStudy";

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvStatus;
    private TextView tvTotalStudyTime;

    private MyCoursesAdapter adapter;
    private final List<CourseVO> myCoursesList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the updated layout
        return inflater.inflate(R.layout.fragment_study_refactored, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Bind views from the new layout
        tvTotalStudyTime = view.findViewById(R.id.tv_total_study_time);
        recyclerView = view.findViewById(R.id.recycler_view_my_courses);
        progressBar = view.findViewById(R.id.progress_bar_study);
        tvStatus = view.findViewById(R.id.tv_status_study);

        setupRecyclerView();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data every time the fragment becomes visible
        loadData();
        loadTotalStudyTime();
    }

    private void loadData() {
        if (!App.isUserLoggedIn()) {
            showError("请先登录以查看您的课程");
            return;
        }

        showLoading();
        fetchMyCourses();
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MyCoursesAdapter(myCoursesList);
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener((adapter, view, position) -> {
            CourseVO course = myCoursesList.get(position);
            if (course == null) return;

            Intent intent = new Intent(getContext(), CourseDetailActivity.class);
            intent.putExtra("course_vo", (Serializable) course);
            startActivity(intent);
        });
    }

    private void fetchMyCourses() {
        long userId = App.getUserId();
        String url = App.BASE_URL + "users/" + userId + "/courses";

        HttpUtils.getWithToken(requireContext(), url, new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        Type listType = new TypeToken<ArrayList<CourseVO>>(){}.getType();
                        List<CourseVO> results = new Gson().fromJson(response, listType);

                        myCoursesList.clear();
                        if (results != null && !results.isEmpty()) {
                            myCoursesList.addAll(results);
                            adapter.notifyDataSetChanged();
                            showContent();
                        } else {
                            showEmpty();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error parsing my courses", e);
                        showError("数据解析失败");
                    }
                });
            }

            @Override
            public void onFailure(IOException e) {
                 if (getActivity() == null) return;
                 getActivity().runOnUiThread(() -> {
                     Log.e(TAG, "Failed to fetch my courses", e);
                     showError("加载失败，请稍后重试");
                 });
            }
        });
    }

    private void loadTotalStudyTime() {
        if (getContext() == null) return;
        SharedPreferences prefs = getContext().getSharedPreferences(VideoPlayerActivity.PREFS_NAME, Context.MODE_PRIVATE);
        long totalStudySeconds = prefs.getLong(VideoPlayerActivity.KEY_TOTAL_STUDY_SECONDS, 0);
        long totalMinutes = totalStudySeconds / 60;
        tvTotalStudyTime.setText(String.format(Locale.getDefault(), "%d 分钟", totalMinutes));
    }

    // --- UI State Management ---

    private void showLoading() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        tvStatus.setVisibility(View.GONE);
    }

    private void showContent() {
        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.VISIBLE);
        tvStatus.setVisibility(View.GONE);
    }

    private void showEmpty() {
        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText("您还没有已报名的课程");
    }

    private void showError(String message) {
        progressBar.setVisibility(View.GONE);
        recyclerView.setVisibility(View.GONE);
        tvStatus.setVisibility(View.VISIBLE);
        tvStatus.setText(message);
    }

    private static class MyCoursesAdapter extends BaseQuickAdapter<CourseVO, BaseViewHolder> {
        public MyCoursesAdapter(List<CourseVO> data) {
            super(R.layout.item_my_course, data);
        }

        @Override
        protected void convert(@NonNull BaseViewHolder holder, CourseVO course) {
            holder.setText(R.id.tv_course_name, course.getName());
            holder.setText(R.id.tv_course_teacher, "主讲教师: " + course.getTeacher());
            ImageView cover = holder.getView(R.id.iv_course_cover);
            Glide.with(getContext()).load(course.getCoverUrl()).placeholder(R.drawable.ic_launcher_background).into(cover);
        }
    }
}
