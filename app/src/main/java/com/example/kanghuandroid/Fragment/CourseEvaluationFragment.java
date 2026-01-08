package com.example.kanghuandroid.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.kanghuandroid.R;

// 关键点：确保继承了 androidx.fragment.app.Fragment
public class CourseEvaluationFragment extends Fragment {

    private final Long id;

    public CourseEvaluationFragment(Long id) {
        this.id = id;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 加载对应的布局文件
        return inflater.inflate(R.layout.fragment_course_evaluation, container, false);
    }
}
