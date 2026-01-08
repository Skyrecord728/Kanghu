package com.example.kanghuandroid.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.example.kanghuandroid.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class FragmentDiscover extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 加载你在问题中提供的布局文件
        return inflater.inflate(R.layout.fragment_discover, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. 绑定视图
        TabLayout tabLayout = view.findViewById(R.id.tab_layout);
        ViewPager2 viewPager = view.findViewById(R.id.view_pager);

        // 2. 创建适配器
        DiscoverPagerAdapter adapter = new DiscoverPagerAdapter(getActivity());
        viewPager.setAdapter(adapter);

        // 3. 将TabLayout和ViewPager2关联起来
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            // 设置每个Tab的标题
            tab.setText(adapter.getPageTitle(position));
        }).attach();
    }

    /**
     * ViewPager2的适配器
     */
    private static class DiscoverPagerAdapter extends FragmentStateAdapter {

        private final List<Fragment> fragments = new ArrayList<>();
        private final List<String> titles = new ArrayList<>();

        public DiscoverPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
            super(fragmentActivity);

            // 在这里添加你的子页面和对应的标题
            fragments.add(new NewsFragment());
            titles.add("资讯");

            //【核心修改】把 ActivityFragment 换成 QuestionFragment
            fragments.add(new QuestionFragment());
            titles.add("问答"); // 同时修改标题
        }


        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return fragments.get(position);
        }

        @Override
        public int getItemCount() {
            return fragments.size();
        }

        // 获取页面标题的方法
        public CharSequence getPageTitle(int position) {
            return titles.get(position);
        }
    }
}
