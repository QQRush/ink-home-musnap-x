package dev.inkhome;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.EnumMap;
import java.util.Map;

/**
 * Name, title and mark for the status line. Opened by holding the status
 * line on the home screen.
 */
public class PersonalizeActivity extends Activity {

    private static final String[] TITLES = {
        "software engineer", "designer", "writer", "student", "researcher", "reader"
    };
    private static final int MARK_COLUMNS = 6;
    private static final int INK = HomeActivity.INK;
    private static final int GRAPHITE = HomeActivity.GRAPHITE;

    private Fonts fonts;
    private Prefs prefs;
    private EditText nameField, titleField;
    private OwnerLine preview;
    private Glyph.Kind mark;
    private final Map<Glyph.Kind, FrameLayout> markCells = new EnumMap<>(Glyph.Kind.class);

    @Override
    protected void attachBaseContext(Context newBase) {
        Configuration configuration = new Configuration(newBase.getResources().getConfiguration());
        configuration.densityDpi = 480;
        super.attachBaseContext(newBase.createConfigurationContext(configuration));
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow();
        w.setStatusBarColor(Color.WHITE);
        w.setNavigationBarColor(Color.WHITE);
        w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        w.getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        fonts = Fonts.get(this);
        prefs = new Prefs(this);
        mark = prefs.mark();
        setContentView(buildUi());
        refresh();
    }

    private View buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(true);
        scroll.setSmoothScrollingEnabled(true);
        scroll.setClipToPadding(false);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(Color.WHITE);
        page.setPadding(dp(58), dp(56), dp(58), dp(48));

        page.addView(text("Make it yours", 46, fonts.display, INK));
        TextView intro = text("Your name and title sit on the black line at the foot of the "
                + "home screen. Leave either one empty to hide it.", 20, fonts.serif, GRAPHITE);
        intro.setLineSpacing(dp(5), 1f);
        page.addView(intro, below(dp(14)));
        page.addView(rule(), below(dp(28), dp(3)));

        page.addView(label("name"), below(dp(34)));
        nameField = field(prefs.name(), "your name", 24);
        page.addView(nameField, below(dp(10)));
        page.addView(rule(), below(dp(10), dp(1)));

        page.addView(label("title"), below(dp(34)));
        titleField = field(prefs.title(), "what you do", 30);
        page.addView(titleField, below(dp(10)));
        page.addView(rule(), below(dp(10), dp(1)));
        page.addView(titleChips(), below(dp(18)));

        page.addView(label("mark"), below(dp(38)));
        page.addView(markGrid(), below(dp(14)));

        page.addView(label("preview"), below(dp(38)));
        preview = new OwnerLine(this);
        preview.setBackgroundColor(INK);
        preview.setPadding(dp(28), 0, dp(28), 0);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(62));
        pp.topMargin = dp(14);
        page.addView(preview, pp);

        scroll.addView(page, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT, ScrollView.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout actionBar = new LinearLayout(this);
        actionBar.setOrientation(LinearLayout.VERTICAL);
        actionBar.setBackgroundColor(Color.WHITE);
        actionBar.setPadding(dp(24), dp(10), dp(24), dp(16));
        actionBar.addView(buttons(), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(68)));
        root.addView(actionBar, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return root;
    }

    private View titleChips() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (final String title : TITLES) {
            TextView chip = text(title, 15, fonts.mono, INK);
            chip.setBackground(outline(Color.WHITE));
            chip.setPadding(dp(14), dp(10), dp(14), dp(10));
            chip.setOnClickListener(v -> {
                titleField.setText(title);
                titleField.setSelection(title.length());
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(10);
            row.addView(chip, lp);
        }
        return row;
    }

    private View markGrid() {
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(MARK_COLUMNS);
        for (int i = 0; i < Glyph.MARKS.length; i++) {
            final Glyph.Kind kind = Glyph.MARKS[i];
            FrameLayout cell = new FrameLayout(this);
            ImageView picture = new ImageView(this);
            picture.setScaleType(ImageView.ScaleType.FIT_XY);
            cell.addView(picture, new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.CENTER));
            cell.setOnClickListener(v -> {
                mark = kind;
                refresh();
            });
            markCells.put(kind, cell);

            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.height = dp(96);
            boolean lastColumn = i % MARK_COLUMNS == MARK_COLUMNS - 1;
            lp.setMargins(0, 0, lastColumn ? 0 : dp(12), dp(12));
            grid.addView(cell, lp);
        }
        return grid;
    }

    private View buttons() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancel = button("Cancel", Color.WHITE, INK);
        cancel.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(68), 1f);
        cp.rightMargin = dp(16);
        row.addView(cancel, cp);

        TextView save = button("Save", INK, Color.WHITE);
        save.setOnClickListener(v -> {
            prefs.save(nameField.getText().toString(), titleField.getText().toString(), mark);
            finish();
        });
        row.addView(save, new LinearLayout.LayoutParams(0, dp(68), 2f));
        return row;
    }

    /** Redraws the mark picker and the preview from the current choices. */
    private void refresh() {
        for (Map.Entry<Glyph.Kind, FrameLayout> e : markCells.entrySet()) {
            boolean chosen = e.getKey() == mark;
            e.getValue().setBackground(outline(chosen ? INK : Color.WHITE));
            ((ImageView) e.getValue().getChildAt(0)).setImageDrawable(
                    new Glyph(e.getKey(), 1.6f, chosen ? Color.WHITE : INK));
        }
        preview.show(nameField.getText().toString().trim(),
                titleField.getText().toString().trim(), mark, "your name");
    }

    private EditText field(String value, String hint, int maxLength) {
        EditText f = new EditText(this);
        f.setText(value);
        f.setHint(hint);
        f.setHintTextColor(0xFF9A9A9A);
        f.setTextSize(26);
        f.setTextColor(INK);
        f.setTypeface(fonts.mono);
        f.setBackground(null);
        f.setPadding(0, 0, 0, 0);
        f.setSingleLine(true);
        f.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        f.setImeOptions(EditorInfo.IME_ACTION_DONE);
        f.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLength)});
        f.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (preview != null) refresh();
            }
        });
        return f;
    }

    private TextView button(String label, int fill, int ink) {
        TextView b = text(label, 19, fonts.monoMedium, ink);
        b.setGravity(Gravity.CENTER);
        b.setBackground(outline(fill));
        return b;
    }

    private TextView label(String s) {
        return text(s, 15, fonts.mono, GRAPHITE);
    }

    private TextView text(String s, float sp, Typeface face, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(face);
        t.setIncludeFontPadding(false);
        return t;
    }

    private GradientDrawable outline(int fill) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setStroke(dp(1.25f), INK);
        return g;
    }

    private View rule() {
        View v = new View(this);
        v.setBackgroundColor(INK);
        return v;
    }

    private LinearLayout.LayoutParams below(int gap) {
        return below(gap, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams below(int gap, int height) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, height);
        lp.topMargin = gap;
        return lp;
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
