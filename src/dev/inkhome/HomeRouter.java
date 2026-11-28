package dev.inkhome;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

/**
 * Boox won't let another app hold the Home role, but its launcher opens its
 * own main screen with an implicit intent, both for Home presses and for
 * jumps between its tabs. This invisible activity answers that intent: Home
 * goes to Ink Home, anything else is handed back to the stock screen as is.
 */
public class HomeRouter extends Activity {

    static final String ACTION_MAIN_SCREEN = "com.onyx.intent.action.MAIN_ACTIVITY";
    static final ComponentName STOCK_MAIN =
            new ComponentName("com.onyx", "com.onyx.reader.main.ui.MainActivity");

    private static final String TAG = "InkHome";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Intent in = getIntent();
        String json = in.getStringExtra("json");

        if (json != null && json.contains("OPEN_HOME")) {
            startActivity(new Intent(this, HomeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        } else {
            try {
                startActivity(new Intent(in).setComponent(STOCK_MAIN));
            } catch (Exception e) {
                Log.w(TAG, "could not forward to the stock screen", e);
            }
        }
        finish();
    }
}
