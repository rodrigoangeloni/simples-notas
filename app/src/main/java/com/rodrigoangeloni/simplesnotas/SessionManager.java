package com.rodrigoangeloni.simplesnotas;

import android.content.Context;
import android.content.SharedPreferences;

public final class SessionManager {
    public static final String PREFS_NAME = "SimplesNotasPrefs";
    public static final String KEY_USER_ID = "logged_in_user_id";
    public static final String KEY_BIOMETRIC_ENABLED = "biometric_enabled";
    public static final String KEY_BIOMETRIC_USER_ID = "biometric_user_id";
    public static final String KEY_LAST_BACKGROUND_AT = "session_last_background_at";
    public static final long SESSION_TIMEOUT_MS = 5 * 60 * 1000L;

    private SessionManager() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static int getLoggedInUserId(Context context) {
        return getLoggedInUserId(prefs(context));
    }

    static int getLoggedInUserId(SharedPreferences prefs) {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public static void setLoggedInUserId(Context context, int userId) {
        setLoggedInUserId(prefs(context), userId);
    }

    static void setLoggedInUserId(SharedPreferences prefs, int userId) {
        prefs.edit()
                .putInt(KEY_USER_ID, userId)
                .remove(KEY_LAST_BACKGROUND_AT)
                .apply();
    }

    public static void clearSession(Context context) {
        clearSession(prefs(context));
    }

    static void clearSession(SharedPreferences prefs) {
        prefs.edit()
                .remove(KEY_USER_ID)
                .remove(KEY_LAST_BACKGROUND_AT)
                .apply();
    }

    public static void onAppBackgrounded(Context context) {
        onAppBackgrounded(prefs(context), System.currentTimeMillis());
    }

    static void onAppBackgrounded(SharedPreferences prefs, long nowMillis) {
        if (getLoggedInUserId(prefs) == -1) {
            return;
        }
        prefs.edit()
                .putLong(KEY_LAST_BACKGROUND_AT, nowMillis)
                .apply();
    }

    public static boolean checkTimeoutOnForeground(Context context) {
        return checkTimeoutOnForeground(prefs(context), System.currentTimeMillis());
    }

    static boolean checkTimeoutOnForeground(SharedPreferences prefs, long nowMillis) {
        int userId = getLoggedInUserId(prefs);
        long lastBackgroundAt = prefs.getLong(KEY_LAST_BACKGROUND_AT, 0L);
        if (userId == -1 || lastBackgroundAt <= 0L) {
            return false;
        }
        if (isExpired(nowMillis, lastBackgroundAt, SESSION_TIMEOUT_MS)) {
            clearSession(prefs);
            return true;
        }
        prefs.edit().remove(KEY_LAST_BACKGROUND_AT).apply();
        return false;
    }

    static boolean isExpired(long nowMillis, long backgroundAtMillis, long timeoutMillis) {
        return backgroundAtMillis > 0L && nowMillis - backgroundAtMillis >= timeoutMillis;
    }
}
