package dev.inkhome;

import android.content.Context;
import android.graphics.Typeface;

/** The two families: Literata for the page, JetBrains Mono for labels. */
final class Fonts {

    final Typeface display, serif, mono, monoMedium, monoBold;

    private static Fonts loaded;

    private Fonts(Context c) {
        display = load(c, "Literata36pt-SemiBold");
        serif = load(c, "Literata-Regular");
        mono = load(c, "JetBrainsMono-Regular");
        monoMedium = load(c, "JetBrainsMono-Medium");
        monoBold = load(c, "JetBrainsMono-Bold");
    }

    static Fonts get(Context c) {
        if (loaded == null) loaded = new Fonts(c.getApplicationContext());
        return loaded;
    }

    private static Typeface load(Context c, String name) {
        return Typeface.createFromAsset(c.getAssets(), "fonts/" + name + ".ttf");
    }
}
