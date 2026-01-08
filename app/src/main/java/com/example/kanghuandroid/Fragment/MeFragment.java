package com.example.kanghuandroid.Fragment;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.kanghuandroid.App; // 引入 App
import com.example.kanghuandroid.Activity.LoginActivity;
import com.example.kanghuandroid.Activity.MainActivity;
import com.example.kanghuandroid.Activity.PointsDetailActivity;
import com.example.kanghuandroid.R;
import com.example.kanghuandroid.utils.HttpUtils; // 引入 HttpUtils
import com.google.gson.JsonObject;

import java.io.IOException;

public class MeFragment extends Fragment {

    // 将需要更新的视图声明为成员变量，方便在网络回调中访问
    private TextView tvUserName;
    private TextView tvTodayPoints;
    private TextView tvTotalPoints;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_me, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 绑定所有视图
        tvUserName = view.findViewById(R.id.tv_user_name);
        tvTodayPoints = view.findViewById(R.id.tv_today_points);
        tvTotalPoints = view.findViewById(R.id.tv_total_points);


        // 2. 设置所有卡片的点击事件
        setupClickListeners(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        // 3. 每次Fragment对用户可见时，都去服务器获取最新的积分信息
        fetchUserPoints();
    }


    /**
     * 从服务器获取用户积分
     */
    private void fetchUserPoints() {
        // 使用我们封装好的 HttpUtils 来发起带 token 的请求
        HttpUtils.getWithToken(requireContext(), App.BASE_URL + "/users/points", new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                Log.d("MeFragment", "获取积分成功: " + response);

                // 使用 GSON 直接解析，不创建DTO
                JsonObject jsonObject = App.gson.fromJson(response, JsonObject.class);
                int todayPoints = jsonObject.get("todayPoints").getAsInt();
                int totalPoints = jsonObject.get("totalPoints").getAsInt();

                // 更新UI
                tvTodayPoints.setText(String.valueOf(todayPoints));
                tvTotalPoints.setText(String.valueOf(totalPoints));
            }

            @Override
            public void onFailure(IOException e) {
                Log.e("MeFragment", "获取积分失败", e);
                Toast.makeText(getContext(), "获取积分失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * 统一设置所有点击事件
     */
    private void setupClickListeners(View view) {
        // --- 卡片1：积分记录 ---
        CardView cardPoints = view.findViewById(R.id.card_points_record);
        cardPoints.setOnClickListener(v -> {
            // 跳转到积分详情页
            startActivity(new Intent(getActivity(), PointsDetailActivity.class));
        });

        // --- 卡片2：学习记录 ---
        setupIconTextItem(view.findViewById(R.id.layout_my_questions), R.drawable.ic_menu_help, "问题集");
        setupIconTextItem(view.findViewById(R.id.layout_my_collections), R.drawable.ic_menu_star, "收藏");
        setupIconTextItem(view.findViewById(R.id.layout_my_messages), R.drawable.ic_dialog_email, "消息中心");
        setupIconTextItem(view.findViewById(R.id.layout_my_practice), R.drawable.ic_menu_myplaces, "我的实践");
        view.findViewById(R.id.layout_my_questions).setOnClickListener(v -> showToast("功能待开发"));
        view.findViewById(R.id.layout_my_collections).setOnClickListener(v -> showToast("功能待开发"));
        view.findViewById(R.id.layout_my_messages).setOnClickListener(v -> showToast("功能待开发"));
        view.findViewById(R.id.layout_my_practice).setOnClickListener(v -> showToast("功能待开发"));


        // --- 卡片3：积分工具 ---
        setupListItem(view.findViewById(R.id.layout_cart), "购物车");
        setupListItem(view.findViewById(R.id.layout_orders), "订单");
        view.findViewById(R.id.layout_orders).findViewById(R.id.divider_view).setVisibility(View.GONE);
        view.findViewById(R.id.layout_cart).setOnClickListener(v -> showToast("功能待开发"));
        view.findViewById(R.id.layout_orders).setOnClickListener(v -> showToast("功能待开发"));


        // --- 卡片4：更多 ---
        View logoutLayout = view.findViewById(R.id.layout_logout);
        setupListItem(logoutLayout, "退出登录");
        logoutLayout.findViewById(R.id.divider_view).setVisibility(View.GONE);
        logoutLayout.setOnClickListener(v -> showLogoutDialog());
    }

    // 显示退出登录确认对话框
    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("退出登录")
                .setMessage("您确定要退出当前账号吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    // 1. 清除本地存储的 token
                    SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_info", Context.MODE_PRIVATE); // <-- 错误在这里
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.remove("token");
                    editor.apply();

                    App.setToken(null);


                    // 3. 跳转到登录页
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    // 清除所有之前的Activity，确保用户不能通过返回键回到主页
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("取消", null)
                .show();
    }


    // 辅助方法，用于设置图标+文字的组合
    private void setupIconTextItem(View view, int iconRes, String title) {
        ImageView icon = view.findViewById(R.id.iv_icon);
        TextView text = view.findViewById(R.id.tv_title);
        icon.setImageResource(iconRes);
        text.setText(title);
    }

    // 辅助方法，用于设置列表项
    private void setupListItem(View view, String title) {
        TextView text = view.findViewById(R.id.tv_list_item);
        text.setText(title);
    }

    // 辅助方法，显示提示
    private void showToast(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }
}
