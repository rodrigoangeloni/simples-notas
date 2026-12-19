package com.rodrigoangeloni.simplesnotas;

import android.content.SharedPreferences;

import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SessionManagerTest {
    private static final long TIMEOUT = 5 * 60 * 1000L;

    @Test public void notExpiredBeforeTimeout() {
        assertFalse(SessionManager.isExpired(1_000_000L + TIMEOUT - 1, 1_000_000L, TIMEOUT));
    }

    @Test public void expiredAtTimeout() {
        assertTrue(SessionManager.isExpired(1_000_000L + TIMEOUT, 1_000_000L, TIMEOUT));
    }

    @Test public void notExpiredWithoutBackgroundTimestamp() {
        assertFalse(SessionManager.isExpired(1_000_000L, 0L, TIMEOUT));
    }

    @Test public void notExpiredIfClockMovedBackwards() {
        assertFalse(SessionManager.isExpired(999_000L, 1_000_000L, TIMEOUT));
    }

    @Test public void backgroundWithoutSessionDoesNotWriteMarker() {
        SharedPreferences prefs = new InMemoryPrefs();
        SessionManager.onAppBackgrounded(prefs, 5_000L);
        assertFalse(prefs.contains(SessionManager.KEY_LAST_BACKGROUND_AT));
    }

    @Test public void foregroundBeforeTimeoutKeepsUserAndClearsMarker() {
        SharedPreferences prefs = new InMemoryPrefs();
        prefs.edit().putInt(SessionManager.KEY_USER_ID, 7)
                .putLong(SessionManager.KEY_LAST_BACKGROUND_AT, 1_000L).apply();
        assertFalse(SessionManager.checkTimeoutOnForeground(prefs, 1_000L + TIMEOUT - 1));
        assertEquals(7, SessionManager.getLoggedInUserId(prefs));
        assertFalse(prefs.contains(SessionManager.KEY_LAST_BACKGROUND_AT));
    }

    @Test public void foregroundAtTimeoutClearsSessionButKeepsBiometrics() {
        SharedPreferences prefs = new InMemoryPrefs();
        prefs.edit().putInt(SessionManager.KEY_USER_ID, 7)
                .putLong(SessionManager.KEY_LAST_BACKGROUND_AT, 1_000L)
                .putBoolean(SessionManager.KEY_BIOMETRIC_ENABLED, true)
                .putInt(SessionManager.KEY_BIOMETRIC_USER_ID, 7).apply();
        assertTrue(SessionManager.checkTimeoutOnForeground(prefs, 1_000L + TIMEOUT));
        assertFalse(prefs.contains(SessionManager.KEY_USER_ID));
        assertFalse(prefs.contains(SessionManager.KEY_LAST_BACKGROUND_AT));
        assertTrue(prefs.getBoolean(SessionManager.KEY_BIOMETRIC_ENABLED, false));
        assertEquals(7, prefs.getInt(SessionManager.KEY_BIOMETRIC_USER_ID, -1));
    }

    @Test public void setLoggedInUserIdClearsStaleBackgroundMarker() {
        SharedPreferences prefs = new InMemoryPrefs();
        prefs.edit().putLong(SessionManager.KEY_LAST_BACKGROUND_AT, 1_000L).apply();
        SessionManager.setLoggedInUserId(prefs, 9);
        assertEquals(9, SessionManager.getLoggedInUserId(prefs));
        assertFalse(prefs.contains(SessionManager.KEY_LAST_BACKGROUND_AT));
    }

    @Test public void foregroundWithoutUserReturnsFalse() {
        SharedPreferences prefs = new InMemoryPrefs();
        prefs.edit().putLong(SessionManager.KEY_LAST_BACKGROUND_AT, 1_000L).apply();
        assertFalse(SessionManager.checkTimeoutOnForeground(prefs, 1_000_000L));
    }
}

class InMemoryPrefs implements SharedPreferences {
    private final Map<String, Object> values = new HashMap<>();

    @Override public Map<String, ?> getAll() {
        return new HashMap<>(values);
    }

    @Override public String getString(String key, String defValue) {
        Object value = values.get(key);
        return value instanceof String ? (String) value : defValue;
    }

    @SuppressWarnings("unchecked")
    @Override public Set<String> getStringSet(String key, Set<String> defValues) {
        Object value = values.get(key);
        return value instanceof Set ? new HashSet<>((Set<String>) value) : defValues;
    }

    @Override public int getInt(String key, int defValue) {
        Object value = values.get(key);
        return value instanceof Integer ? (Integer) value : defValue;
    }

    @Override public long getLong(String key, long defValue) {
        Object value = values.get(key);
        return value instanceof Long ? (Long) value : defValue;
    }

    @Override public float getFloat(String key, float defValue) {
        Object value = values.get(key);
        return value instanceof Float ? (Float) value : defValue;
    }

    @Override public boolean getBoolean(String key, boolean defValue) {
        Object value = values.get(key);
        return value instanceof Boolean ? (Boolean) value : defValue;
    }

    @Override public boolean contains(String key) {
        return values.containsKey(key);
    }

    @Override public Editor edit() {
        return new Editor() {
            @Override public Editor putString(String key, String value) {
                values.put(key, value);
                return this;
            }

            @Override public Editor putStringSet(String key, Set<String> valuesSet) {
                values.put(key, valuesSet == null ? null : new HashSet<>(valuesSet));
                return this;
            }

            @Override public Editor putInt(String key, int value) {
                values.put(key, value);
                return this;
            }

            @Override public Editor putLong(String key, long value) {
                values.put(key, value);
                return this;
            }

            @Override public Editor putFloat(String key, float value) {
                values.put(key, value);
                return this;
            }

            @Override public Editor putBoolean(String key, boolean value) {
                values.put(key, value);
                return this;
            }

            @Override public Editor remove(String key) {
                values.remove(key);
                return this;
            }

            @Override public Editor clear() {
                values.clear();
                return this;
            }

            @Override public boolean commit() {
                return true;
            }

            @Override public void apply() {
            }
        };
    }

    @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
    }

    @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {
    }
}
