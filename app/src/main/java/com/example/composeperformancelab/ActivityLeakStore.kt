package com.example.composeperformancelab

import android.app.Activity

/**
 * INTENTIONAL MEMORY LEAK FOR LEARNING.
 *
 * A process-wide singleton keeps strong references to Activity instances.
 * Activities should not be stored this way. Recreating the Activity leaves
 * the previous instance reachable, so it cannot be garbage-collected.
 */
object ActivityLeakStore {
    private val retainedActivities = mutableListOf<Activity>()

    fun retain(activity: Activity) {
        retainedActivities += activity
    }

    fun retainedCount(): Int = retainedActivities.size

    // Deliberately no clear() method: the leak should remain reproducible.
}
