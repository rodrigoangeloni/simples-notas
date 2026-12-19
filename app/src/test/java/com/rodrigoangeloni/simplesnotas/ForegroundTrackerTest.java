package com.rodrigoangeloni.simplesnotas;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ForegroundTrackerTest {
    @Test public void stoppingLastActivitySignalsBackground() {
        ForegroundTracker tracker = new ForegroundTracker();
        tracker.onActivityStarted();
        assertTrue(tracker.onActivityStopped());
    }

    @Test public void navigationBetweenActivitiesDoesNotSignalBackground() {
        ForegroundTracker tracker = new ForegroundTracker();
        tracker.onActivityStarted();
        tracker.onActivityStarted();
        assertFalse(tracker.onActivityStopped());
        assertTrue(tracker.onActivityStopped());
    }

    @Test public void startingNewSessionAfterBackgroundCountsAgain() {
        ForegroundTracker tracker = new ForegroundTracker();
        tracker.onActivityStarted();
        assertTrue(tracker.onActivityStopped());
        tracker.onActivityStarted();
        assertTrue(tracker.onActivityStopped());
    }
}
