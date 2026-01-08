// D:/KangHuAndroid2/app/src/main/java/com/example/kanghuandroid/Activity/CourseCategoryActivity.java

package com.example.kanghuandroid.Activity;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kanghuandroid.Adapter.CourseAdapter;
import com.example.kanghuandroid.R;
// 1. 导入 Course 类
import com.example.kanghuandroid.model.Course;

import java.util.ArrayList;
import java.util.List;

public class CourseCategoryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_category);

        RecyclerView rv = findViewById(R.id.recyclerViewCourse);
        rv.setLayoutManager(new GridLayoutManager(this, 2));

        // 2. 将列表的泛型从 CourseDTO 修改为 Course
        List<Course> list = new ArrayList<>();

        // 3. 直接创建 Course 对象，而不是 CourseDTO 对象
        list.add(new Course(1,"中医康复","王老师","",200,1500,0));
        list.add(new Course(2,"运动康复","李老师","",180,1200,0));

        // 现在 list 的类型是 List<Course>，与 CourseAdapter 构造函数的要求匹配
        CourseAdapter adapter = new CourseAdapter(list);
        rv.setAdapter(adapter);

        // 4. 修改点击事件监听器以适应新的数据类型
        adapter.setOnItemClickListener((adapterInstance, view, position) -> {
            // 从 adapterInstance 获取的对象现在是 Course 类型
            Course course = (Course) adapterInstance.getItem(position);
            if (course == null) return;

            Intent i = new Intent(this, CourseDetailActivity.class);
            i.putExtra("id",course.getId());
            startActivity(i);
        });
    }
}
