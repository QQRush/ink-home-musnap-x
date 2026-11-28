package dev.inkhome;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;

/** Stands in for an app's icon in the list: its first letter in a ring. */
final class Monogram extends Drawable {

    private final String text;
    private final float ringWidth;
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint letters = new Paint(Paint.ANTI_ALIAS_FLAG);

    Monogram(String text, Typeface face, float ringWidthPx) {
        this.text = text;
        this.ringWidth = ringWidthPx;
        ring.setColor(Color.BLACK);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(ringWidthPx);
        letters.setTypeface(face);
        letters.setTextAlign(Paint.Align.CENTER);
        letters.setColor(Color.BLACK);
    }

    @Override
    public void draw(Canvas c) {
        Rect b = getBounds();
        float size = Math.min(b.width(), b.height());
        float cx = b.exactCenterX(), cy = b.exactCenterY();
        c.drawCircle(cx, cy, size / 2 - ringWidth, ring);
        letters.setTextSize(size * 0.5f);
        Paint.FontMetrics fm = letters.getFontMetrics();
        c.drawText(text, cx, cy - (fm.ascent + fm.descent) / 2f, letters);
    }

    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter filter) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
