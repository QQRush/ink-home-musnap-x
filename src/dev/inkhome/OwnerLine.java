package dev.inkhome;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * "mark  name > title", white on black. Used on the home screen's status line
 * and as the live preview on the personalize screen.
 */
final class OwnerLine extends LinearLayout {

    private final Fonts fonts;
    private final ImageView mark, chevron;
    private final TextView name, title;

    OwnerLine(Context context) {
        super(context);
        fonts = Fonts.get(context);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);

        mark = image();
        addView(mark, box(26, 0, 14));
        name = label();
        addView(name);
        chevron = image();
        chevron.setImageDrawable(new Glyph(Glyph.Kind.CHEVRON, 1.5f, Color.WHITE));
        addView(chevron, box(20, 12, 12));
        title = label();
        title.setTypeface(fonts.mono);
        addView(title);
    }

    /** whenEmpty is shown in place of the name if there is nothing to show. */
    void show(String who, String what, Glyph.Kind kind, String whenEmpty) {
        mark.setImageDrawable(new Glyph(kind, 2.2f, Color.WHITE));

        boolean nothing = who.isEmpty() && what.isEmpty();
        boolean both = !who.isEmpty() && !what.isEmpty();
        name.setTypeface(nothing ? fonts.mono : fonts.monoBold);
        name.setText(nothing ? whenEmpty : who.isEmpty() ? what : who);
        title.setText(what);
        chevron.setVisibility(both ? View.VISIBLE : View.GONE);
        title.setVisibility(both ? View.VISIBLE : View.GONE);
    }

    private TextView label() {
        TextView t = new TextView(getContext());
        t.setTextSize(19);
        t.setTextColor(Color.WHITE);
        t.setSingleLine(true);
        t.setIncludeFontPadding(false);
        return t;
    }

    private ImageView image() {
        ImageView v = new ImageView(getContext());
        v.setScaleType(ImageView.ScaleType.FIT_XY);
        return v;
    }

    private LayoutParams box(int sizeDp, int leftDp, int rightDp) {
        float density = getResources().getDisplayMetrics().density;
        int size = Math.round(sizeDp * density);
        LayoutParams lp = new LayoutParams(size, size);
        lp.leftMargin = Math.round(leftDp * density);
        lp.rightMargin = Math.round(rightDp * density);
        return lp;
    }
}
