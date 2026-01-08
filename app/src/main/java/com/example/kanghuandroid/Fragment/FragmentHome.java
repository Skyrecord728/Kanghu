package com.example.kanghuandroid.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.example.kanghuandroid.Activity.CourseCategoryActivity;
import com.example.kanghuandroid.Activity.CourseDetailActivity;
import com.example.kanghuandroid.Activity.SearchActivity;
import com.example.kanghuandroid.Adapter.BannerAdapter;
import com.example.kanghuandroid.App;
import com.example.kanghuandroid.R;
import com.example.kanghuandroid.model.vo.CourseVO;
import com.example.kanghuandroid.utils.HttpUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class FragmentHome extends Fragment {

    private ViewPager2 viewPager2;
    private LinearLayout indicatorLayout;
    private LinearLayout layoutMoreCourse;
    private EditText etSearch;

    private LinearLayout courseRecommend1, courseRecommend2, courseRecommend3, courseRecommend4;
    private LinearLayout courseRank1, courseRank2, courseRank3;

    private final List<String> bannerImageList = new ArrayList<>();
    private final List<CourseVO> bannerCourseList = new ArrayList<>();
    private final List<CourseVO> recommendCourseList = new ArrayList<>();
    private final List<CourseVO> rankCourseList = new ArrayList<>();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        bindViews(view);
        setupStaticClickListeners();
        fetchBannerData();
        fetchRecommendData();
        fetchRankListData();
        return view;
    }

    private void bindViews(View view) {
        viewPager2 = view.findViewById(R.id.viewPagerBanner);
        indicatorLayout = view.findViewById(R.id.indicatorLayout);
        layoutMoreCourse = view.findViewById(R.id.layoutMoreCourse);
        etSearch = view.findViewById(R.id.etSearch);

        courseRecommend1 = view.findViewById(R.id.course_recommend_1);
        courseRecommend2 = view.findViewById(R.id.course_recommend_2);
        courseRecommend3 = view.findViewById(R.id.course_recommend_3);
        courseRecommend4 = view.findViewById(R.id.course_recommend_4);

        courseRank1 = view.findViewById(R.id.course_rank_1);
        courseRank2 = view.findViewById(R.id.course_rank_2);
        courseRank3 = view.findViewById(R.id.course_rank_3);
    }

    private void setupStaticClickListeners() {
        etSearch.setFocusable(false);
        etSearch.setOnClickListener(v -> startActivity(new Intent(requireActivity(), SearchActivity.class)));
        layoutMoreCourse.setOnClickListener(v -> startActivity(new Intent(requireActivity(), CourseCategoryActivity.class)));
    }

    private void fetchBannerData() {
        HttpUtils.getWithToken(requireContext(), App.BASE_URL + "/courses/banner", new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        bannerImageList.clear();
                        bannerCourseList.clear();
                        JsonArray jsonArray = App.gson.fromJson(response, JsonArray.class);
                        for (JsonElement element : jsonArray) {
                            CourseVO course = App.gson.fromJson(element, CourseVO.class);
                            bannerCourseList.add(course);
                            if (course.getCoverUrl() != null && !course.getCoverUrl().isEmpty()) {
                                bannerImageList.add(course.getCoverUrl());
                            }
                        }
                        setupBanner();
                    } catch (Exception e) {
                        Log.e("BannerParseError", "解析Banner数据失败", e);
                    }
                });
            }

            @Override
            public void onFailure(IOException e) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "加载轮播图失败", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void fetchRecommendData() {
        HttpUtils.getWithToken(requireContext(), App.BASE_URL + "/courses/recommend", new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        recommendCourseList.clear();
                        JsonArray jsonArray = App.gson.fromJson(response, JsonArray.class);
                        for (JsonElement element : jsonArray) {
                            recommendCourseList.add(App.gson.fromJson(element, CourseVO.class));
                        }
                        updateRecommendAndRankCoursesUI();
                    } catch (Exception e) {
                        Log.e("RecommendParseError", "解析推荐课程数据失败", e);
                    }
                });
            }

            @Override
            public void onFailure(IOException e) {
                 if (getActivity() == null) return;
                 getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "加载推荐课程失败", Toast.LENGTH_SHORT).show());
            }
        });
    }
    private void fetchRankListData() {
        HttpUtils.getWithToken(requireContext(), App.BASE_URL + "/courses/ranklist", new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    try {
                        rankCourseList.clear();
                        JsonArray jsonArray = App.gson.fromJson(response, JsonArray.class);
                        for (JsonElement element : jsonArray) {
                            rankCourseList.add(App.gson.fromJson(element, CourseVO.class));
                        }
                        updateRecommendAndRankCoursesUI();
                    } catch (Exception e) {
                        Log.e("RankParseError", "解析推荐课程数据失败", e);
                    }
                });
            }

            @Override
            public void onFailure(IOException e) {
                 if (getActivity() == null) return;
                 getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "加载排名课程失败", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void setupBanner() {
        if (getContext() == null) return;
        BannerAdapter adapter = new BannerAdapter(requireContext(), bannerImageList);
        viewPager2.setAdapter(adapter);
        adapter.setOnItemClickListener(position -> {
            if (position < bannerCourseList.size()) {
                openCourseDetail(bannerCourseList.get(position));
            }
        });
        setupIndicator(bannerImageList.size());
        setupAutoSwipe();
    }

    /**
     * 统一更新推荐课程和排行榜的UI
     */
    private void updateRecommendAndRankCoursesUI() {
        // 更新推荐课程 (假设有4个)
        updateCourseCard(courseRecommend1, 0, false);
        updateCourseCard(courseRecommend2, 1, false);
        updateCourseCard(courseRecommend3, 2, false);
        updateCourseCard(courseRecommend4, 3, false);

        // 更新排行榜 (假设有3个)
        updateCourseCard(courseRank1, 0, true);
        updateCourseCard(courseRank2, 1, true);
        updateCourseCard(courseRank3, 2, true);
    }

    /**
     * 更新单个课程卡片的通用方法
     * @param courseCard The LinearLayout view for the card.
     * @param index The index in the recommendCourseList.
     * @param isRankCard True if this is a ranking card (which might have more details like a teacher).
     */
    private void updateCourseCard(LinearLayout courseCard, int index, boolean isRankCard) {
        if (getContext() == null || courseCard == null ) {
            if (courseCard != null) courseCard.setVisibility(View.GONE);
            return;
        }

        courseCard.setVisibility(View.VISIBLE);
        CourseVO course = null;

        if (!isRankCard){

            course = recommendCourseList.get(index);
            ImageView ivCover;
            TextView score;
            TextView sales;
            switch (index){
                case 0 : {
                    ivCover = courseCard.findViewById(R.id.cover1);
                    score = courseCard.findViewById(R.id.score1);
                    sales = courseCard.findViewById(R.id.sales1);
                    break;
                }
                case 1 : {
                    ivCover = courseCard.findViewById(R.id.cover2);
                    score = courseCard.findViewById(R.id.score2);
                    sales = courseCard.findViewById(R.id.sales2);
                    break;
                }
                case 2 : {
                    ivCover = courseCard.findViewById(R.id.cover3);
                    score = courseCard.findViewById(R.id.score3);
                    sales = courseCard.findViewById(R.id.sales3);
                    break;
                }
                case 3 : {
                    ivCover = courseCard.findViewById(R.id.cover4);
                    score = courseCard.findViewById(R.id.score4);
                    sales = courseCard.findViewById(R.id.sales4);
                    break;
                }
                default: {
                    ivCover = null;
                    score = null;
                    sales = null;
                }
            }

            if (score != null) {
                score.setText("积分: " + course.getScore());
            }
            if (sales != null) {
                sales.setText("购买人数: " + course.getSales() + "人");
            }
            if (ivCover != null) {
                Glide.with(requireContext()).load(course.getCoverUrl()).placeholder(R.drawable.ic_launcher_background).into(ivCover);
            }

        }

        // 如果是排行榜卡片，额外更新教师信息
        if (isRankCard) {

            course = rankCourseList.get(index);

            ImageView cover;
            TextView name;
            TextView sales2;

            switch (index){
                case 0:{
                    cover = courseCard.findViewById(R.id.rankCover1);
                    name = courseCard.findViewById(R.id.name1);
                    sales2 = courseCard.findViewById(R.id.buy1);
                    break;
                }
                case 1:{
                    cover = courseCard.findViewById(R.id.rankCover2);
                    name = courseCard.findViewById(R.id.name2);
                    sales2 = courseCard.findViewById(R.id.buy2);
                    break;
                }
                case 2:{
                    cover = courseCard.findViewById(R.id.rankCover3);
                    name = courseCard.findViewById(R.id.name3);
                    sales2 = courseCard.findViewById(R.id.buy3);
                    break;
                }
                default:{
                    cover = null;
                    name = null;
                    sales2 = null;
                }
            }
            Glide.with(requireContext()).load(course.getCoverUrl()).placeholder(R.drawable.ic_launcher_background).into(cover);
            name.setText(course.getName());
            sales2.setText("购买人数: " + course.getSales() + "人");


        }

        CourseVO finalCourse = course;
        courseCard.setOnClickListener(v -> openCourseDetail(finalCourse));
    }


    private void openCourseDetail(CourseVO course) {
        if (course == null) return;
        Intent intent = new Intent(requireActivity(), CourseDetailActivity.class);
        intent.putExtra("id", course.getId());
        startActivity(intent);
    }

    private void setupIndicator(int count) {
        if (getContext() == null || indicatorLayout == null) return;
        indicatorLayout.removeAllViews();
        if (count <= 1) return;

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 0, 8, 0);

        for (int i = 0; i < count; i++) {
            ImageView iv = new ImageView(requireContext());
            iv.setImageResource(R.drawable.indicator_inactive);
            iv.setLayoutParams(params);
            indicatorLayout.addView(iv);
        }
        setCurrentIndicator(0);
    }

    private void setCurrentIndicator(int index) {
        if (indicatorLayout == null) return;
        for (int i = 0; i < indicatorLayout.getChildCount(); i++) {
            ImageView iv = (ImageView) indicatorLayout.getChildAt(i);
            iv.setImageResource(i == index ? R.drawable.indicator_active : R.drawable.indicator_inactive);
        }
    }

    private void setupAutoSwipe() {
        handler.removeCallbacks(runnable);
        if (bannerImageList.size() > 1) {
            runnable = () -> {
                int next = (viewPager2.getCurrentItem() + 1) % bannerImageList.size();
                viewPager2.setCurrentItem(next, true);
            };
            handler.postDelayed(runnable, 3000);

            viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    setCurrentIndicator(position);
                }

                @Override
                public void onPageScrollStateChanged(int state) {
                    if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                        handler.removeCallbacks(runnable);
                    } else if (state == ViewPager2.SCROLL_STATE_IDLE) {
                        handler.postDelayed(runnable, 3000);
                    }
                }
            });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(runnable);
    }
}
