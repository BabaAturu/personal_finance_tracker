package com.example.personalfinancetracker.frontend.ui.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import com.example.personalfinancetracker.R;
import java.util.ArrayList;
import java.util.List;

public class DonutChartView extends View {

    private Paint paint;
    private RectF rectF;
    private float strokeWidth = 60f;
    private List<Segment> segments = new ArrayList<>();

    public static class Segment {
        public int color; // This should be the resolved color, not resource ID
        public float value;

        public Segment(int color, float value) {
            this.color = color;
            this.value = value;
        }
    }

    public DonutChartView(Context context) {
        super(context);
        init();
    }

    public DonutChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        paint = new Paint();
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(strokeWidth);
        rectF = new RectF();
    }

    public void setData(List<Segment> newSegments) {
        this.segments = newSegments;
        invalidate(); // Redraw
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();
        float radius = Math.min(width, height) / 2 - (strokeWidth / 2 + 20); // Adjust radius to fit stroke

        rectF.set(width / 2 - radius, height / 2 - radius, width / 2 + radius, height / 2 + radius);

        if (segments == null || segments.isEmpty()) {
            // Draw a grey circle if no data
            paint.setColor(ContextCompat.getColor(getContext(), R.color.surface_dark));
            canvas.drawArc(rectF, 0, 360, false, paint);
            return;
        }

        float total = 0;
        for (Segment s : segments) total += s.value;

        if (total == 0) return;

        float currentAngle = -90f; // Start from top
        for (Segment s : segments) {
            float sweepAngle = (s.value / total) * 360f;
            paint.setColor(s.color);
            canvas.drawArc(rectF, currentAngle, sweepAngle, false, paint);
            currentAngle += sweepAngle;
        }
    }
}
