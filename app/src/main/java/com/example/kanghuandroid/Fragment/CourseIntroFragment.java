package com.example.kanghuandroid.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.kanghuandroid.R;

public class CourseIntroFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_course_intro, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvTeacher = view.findViewById(R.id.tv_teacher_name_intro);
        TextView tvDesc = view.findViewById(R.id.tv_course_desc_intro);

        // 从Activity获取数据并设置
        if (getArguments() != null) {
            String teacherName = getArguments().getString("teacher_name");
            String courseDesc = getArguments().getString("course_desc");
            tvTeacher.setText(teacherName);
            tvDesc.setText(courseDesc);
        }
    }

    // 提供一个静态方法来创建Fragment实例并传递参数
    public static CourseIntroFragment newInstance(String teacherName, String courseDesc) {
        CourseIntroFragment fragment = new CourseIntroFragment();
        Bundle args = new Bundle();
        args.putString("teacher_name", teacherName);
        args.putString("course_desc", courseDesc);
        fragment.setArguments(args);
        return fragment;
    }
}
