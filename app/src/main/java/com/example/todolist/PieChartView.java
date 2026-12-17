package com.example.todolist;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class PieChartView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();

    private final float[] sweeps = {80f, 70f, 60f, 80f, 70f}; // must sum to 360
    private final int[] colors = {
            Color.parseColor("#FFD700"), // Academics - yellow
            Color.parseColor("#E05555"), // Hobbies   - red
            Color.parseColor("#5599FF"), // Fitness   - blue
            Color.parseColor("#A855F7"), // Fun       - purple
            Color.parseColor("#22C55E")  // Work      - green
    };

    public PieChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(cx, cy) - 8f;

        oval.set(cx - radius, cy - radius, cx + radius, cy + radius);

        float startAngle = -90f;
        for (int i = 0; i < sweeps.length; i++) {
            paint.setColor(colors[i]);
            canvas.drawArc(oval, startAngle, sweeps[i], true, paint);
            startAngle += sweeps[i];
        }
    }
}