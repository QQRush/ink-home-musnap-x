package dev.inkhome;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import java.util.Calendar;

/**
 * The year as a bar: a solid block for each month so far, cut off at today,
 * then a thin line with a tick per month for what's left.
 */
final class YearBar extends Drawable {

    private final Paint spent = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint left = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float thick, thin, gap;

    YearBar(int spentColor, int leftColor, float thickPx, float thinPx, float gapPx) {
        spent.setColor(spentColor);
        left.setColor(leftColor);
        thick = thickPx;
        thin = thinPx;
        gap = gapPx;
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        Calendar now = Calendar.getInstance();
        int days = now.getActualMaximum(Calendar.DAY_OF_YEAR);
        int today = now.get(Calendar.DAY_OF_YEAR);
        float cy = b.exactCenterY();
        float perDay = b.width() / (float) days;
        float todayX = b.left + today * perDay;

        c.drawRect(todayX, cy - thin / 2, b.right, cy + thin / 2, left);

        Calendar month = Calendar.getInstance();
        month.set(Calendar.DAY_OF_MONTH, 1);
        for (int m = 0; m < 12; m++) {
            month.set(Calendar.MONTH, m);
            float start = b.left + (month.get(Calendar.DAY_OF_YEAR) - 1) * perDay;
            float end = start + month.getActualMaximum(Calendar.DAY_OF_MONTH) * perDay;
            if (start < todayX) {
                c.drawRect(start, cy - thick / 2, Math.min(end - gap, todayX), cy + thick / 2, spent);
            } else {
                c.drawRect(start - thin / 2, cy - thick / 2, start + thin / 2, cy + thick / 2, left);
            }
        }
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter filter) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
