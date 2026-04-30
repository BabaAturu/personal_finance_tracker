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

public class TrendChartView extends View {

    private Paint barPaint;
    private Paint axisPaint;
    private Paint textPaint;
    private List<DataPoint> dataPoints = new ArrayList<>();
    private RectF tempRect = new RectF();

    public static class DataPoint {
        public String label;
        public float value;

        public DataPoint(String label, float value) {
            this.label = label;
            this.value = value;
        }
    }

    public TrendChartView(Context context) {
        super(context);
        init();
    }

    public TrendChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setStyle(Paint.Style.FILL);
        barPaint.setColor(ContextCompat.getColor(getContext(), R.color.primary_teal));

        axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisPaint.setStyle(Paint.Style.STROKE);
        axisPaint.setStrokeWidth(3f);
        axisPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(ContextCompat.getColor(getContext(), R.color.text_secondary));
        textPaint.setTextSize(22f);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    public void setData(List<DataPoint> data) {
        this.dataPoints = data;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();
        float paddingBottom = 50f;
        float paddingSides = 40f;
        float paddingTop = 30f;
        
        float chartWidth = width - (2 * paddingSides);
        float chartHeight = height - paddingBottom - paddingTop;

        // Draw X-Axis
        canvas.drawLine(paddingSides, height - paddingBottom, width - paddingSides, height - paddingBottom, axisPaint);

        if (dataPoints == null || dataPoints.isEmpty()) {
            textPaint.setTextSize(30f);
            canvas.drawText("No data for this period", width / 2, height / 2, textPaint);
            textPaint.setTextSize(22f);
            return;
        }

        float maxValue = 0;
        for (DataPoint dp : dataPoints) {
            if (dp.value > maxValue) maxValue = dp.value;
        }
        if (maxValue == 0) maxValue = 1;

        float spacing = 15f;
        float totalSpacing = spacing * (dataPoints.size() + 1);
        float barWidth = (chartWidth - totalSpacing) / dataPoints.size();
        
        float x = paddingSides + spacing;

        for (DataPoint dp : dataPoints) {
            float barHeight = (dp.value / maxValue) * chartHeight;
            // Ensure bar has a minimum height if value > 0
            if (dp.value > 0 && barHeight < 5f) barHeight = 5f;
            
            tempRect.set(x, height - paddingBottom - barHeight, x + barWidth, height - paddingBottom);
            canvas.drawRect(tempRect, barPaint);

            // Draw label every Nth item if too many
            if (dataPoints.size() <= 10 || dataPoints.indexOf(dp) % (dataPoints.size()/5) == 0) {
                canvas.drawText(dp.label, x + (barWidth / 2), height - paddingBottom + 35f, textPaint);
            }

            x += barWidth + spacing;
        }
    }
}
