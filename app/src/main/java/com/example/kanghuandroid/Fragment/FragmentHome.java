package com.example.kanghuandroid.Fragment;// HomeFragment.java
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.kanghuandroid.Activity.AdvertisementDetailActivity;
import com.example.kanghuandroid.Adapter.BannerAdapter;
import com.example.kanghuandroid.R;

public class FragmentHome extends Fragment {

    private ViewPager2 viewPager2;
    private LinearLayout indicatorLayout;
    private int[] images = {R.drawable.banner1, R.drawable.banner2, R.drawable.banner3};
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        viewPager2 = view.findViewById(R.id.viewPagerBanner);
        indicatorLayout = view.findViewById(R.id.indicatorLayout);

        BannerAdapter adapter = new BannerAdapter(getContext(), images);
        viewPager2.setAdapter(adapter);

        // 设置指示器
        setupIndicator(images.length);
        setCurrentIndicator(0);

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                setCurrentIndicator(position);
            }
        });

        // 自动轮播
        runnable = new Runnable() {
            @Override
            public void run() {
                int next = (viewPager2.getCurrentItem() + 1) % images.length;
                viewPager2.setCurrentItem(next, true);
                handler.postDelayed(this, 3000);
            }
        };
        handler.postDelayed(runnable, 3000);

        // 点击跳转课程详情
        adapter.setOnItemClickListener(position -> {
            Intent intent = new Intent(getContext(), AdvertisementDetailActivity.class);
            intent.putExtra("course_id", position); // 可以用 position 或实际 ID
            startActivity(intent);
        });

        return view;
    }

    private void setupIndicator(int count) {
        ImageView[] indicators = new ImageView[count];
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(8, 0, 8, 0);

        for (int i = 0; i < count; i++) {
            indicators[i] = new ImageView(getContext());
            indicators[i].setImageResource(R.drawable.indicator_inactive); // 默认灰色
            indicators[i].setLayoutParams(params);
            indicatorLayout.addView(indicators[i]);
        }
    }

    private void setCurrentIndicator(int index) {
        for (int i = 0; i < indicatorLayout.getChildCount(); i++) {
            ImageView imageView = (ImageView) indicatorLayout.getChildAt(i);
            if (i == index) {
                imageView.setImageResource(R.drawable.indicator_active); // 当前选中
            } else {
                imageView.setImageResource(R.drawable.indicator_inactive);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        handler.removeCallbacks(runnable);
    }
}
