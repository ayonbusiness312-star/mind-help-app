package com.ayonx.mindhelp;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.HapticFeedbackConstants;
import android.webkit.JavascriptInterface;
import java.io.OutputStream;

public class ParadoxBridge {
    private final Context context;
    private final Activity activity;
    public ParadoxBridge(Activity a) { activity = a; context = a.getApplicationContext(); }

    @JavascriptInterface
    public String saveToDownloads(String filename, String content) {
        try {
            String safe = filename == null ? "paradox-backup.json" : filename.replaceAll("[^A-Za-z0-9._-]", "_");
            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, safe);
            values.put(MediaStore.Downloads.MIME_TYPE, "application/json");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Paradox");
            Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri == null) return "Could not create a file in Downloads.";
            try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new Exception("Could not open backup file.");
                out.write((content == null ? "" : content).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                out.flush();
            }
            return "OK";
        } catch (Exception e) { return "Backup save failed: " + e.getMessage(); }
    }

    @JavascriptInterface
    public void syncTimer(String phase, long endAt, boolean paused) {
        android.content.SharedPreferences p = context.getSharedPreferences("paradox_native_timer", Context.MODE_PRIVATE);
        p.edit().putString("phase", phase).putLong("endAt", endAt).putBoolean("paused", paused).apply();
        if (paused || endAt <= System.currentTimeMillis() || !("focus".equals(phase) || "rest".equals(phase))) {
            ParadoxAlarmReceiver.cancel(context);
        } else {
            ParadoxAlarmReceiver.schedule(context, phase, endAt);
        }
    }

    @JavascriptInterface
    public void haptic() {
        activity.runOnUiThread(() -> {
            try { activity.getWindow().getDecorView().performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP); }
            catch (Exception ignored) {}
        });
    }
}