package com.rodrigoangeloni.simplesnotas;

final class ForegroundTracker {
    private int startedActivities = 0;

    void onActivityStarted() {
        startedActivities++;
    }

    boolean onActivityStopped() {
        startedActivities--;
        return startedActivities == 0;
    }
}
