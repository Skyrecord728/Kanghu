package com.example.kanghuandroid.Adapter;

import androidx.annotation.NonNull;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.example.kanghuandroid.R;
import com.example.kanghuandroid.model.Course;
import java.util.List;

// 1. 继承 BaseQuickAdapter，并指定数据类型为 CourseDTO 和 ViewHolder 为 BaseViewHolder
public class CourseAdapter extends BaseQuickAdapter<Course, BaseViewHolder> {
    public CourseAdapter(List<Course> data) {
        // 第一个泛型参数和构造函数参数都使用 Course
        super(R.layout.item_course, data);
    }

    @Override
    protected void convert(@NonNull BaseViewHolder helper, Course item) {
        // 在这里绑定数据，例如:
        // helper.setText(R.id.course_name, item.getCourseName());
    }
}