package com.example.kanghuandroid.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;

public class FlowLayout extends ViewGroup {

    public FlowLayout(Context context) {
        super(context);
    }

    public FlowLayout(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int x = 0, y = 0, rowHeight = 0;

        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            measureChild(child, widthMeasureSpec, heightMeasureSpec);

            if (x + child.getMeasuredWidth() > width) {
                x = 0;
                y += rowHeight;
                rowHeight = 0;
            }

            x += child.getMeasuredWidth();
            rowHeight = Math.max(rowHeight, child.getMeasuredHeight());
        }
        y += rowHeight;
        setMeasuredDimension(width, y);
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        int x = 0, y = 0, rowHeight = 0;

        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);

            if (x + child.getMeasuredWidth() > getWidth()) {
                x = 0;
                y += rowHeight;
                rowHeight = 0;
            }

            child.layout(x, y,
                    x + child.getMeasuredWidth(),
                    y + child.getMeasuredHeight());

            x += child.getMeasuredWidth();
            rowHeight = Math.max(rowHeight, child.getMeasuredHeight());
        }
    }
}
