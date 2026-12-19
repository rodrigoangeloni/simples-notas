package com.rodrigoangeloni.simplesnotas;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;

public class SimplesNotasApp extends Application implements Application.ActivityLifecycleCallbacks {
    private final ForegroundTracker foregroundTracker = new ForegroundTracker();

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(this);
    }

    @Override
    public void onActivityStarted(Activity activity) {
        foregroundTracker.onActivityStarted();
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (foregroundTracker.onActivityStopped()) {
            SessionManager.onAppBackgrounded(this);
        }
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityResumed(Activity activity) {
    }

    @Override
    public void onActivityPaused(Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
    }
}
