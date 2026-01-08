package com.example.kanghuandroid.Adapter;// com/example/kanghuandroid/Adapter/DiscoveryPagerAdapter.java

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
// import androidx.fragment.app.FragmentActivity; // 可以删除这一行了
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.kanghuandroid.Fragment.FeedbackFragment; // 确保路径正确
import com.example.kanghuandroid.Fragment.InfoFragment;     // 确保路径正确

public class DiscoveryPagerAdapter extends FragmentStateAdapter {

    private static final int NUM_TABS = 2;

    // --- 这里是修改的关键 ---
    // 将 FragmentActivity 修改为 Fragment
    public DiscoveryPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new InfoFragment();
            case 1:
            default:
                return new FeedbackFragment();
        }
    }

    @Override
    public int getItemCount() {
        return NUM_TABS;
    }
}
