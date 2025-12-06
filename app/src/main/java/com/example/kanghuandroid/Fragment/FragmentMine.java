package com.example.kanghuandroid.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.kanghuandroid.Activity.MainActivity;
import com.example.kanghuandroid.R;

public class FragmentMine extends Fragment {

    TextView tvUserId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_mine, container, false);

        tvUserId = v.findViewById(R.id.tvUserId);
        tvUserId.setText("用户ID：" + MainActivity.LOGIN_USER);

        return v;
    }
}


