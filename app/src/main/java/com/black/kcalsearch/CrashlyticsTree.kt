package com.black.kcalsearch

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

/**
 * Forwards warning/error logs to Crashlytics in release builds so that
 * non-fatal exceptions and their context show up alongside crash reports.
 */
class CrashlyticsTree : Timber.Tree() {
    override fun isLoggable(
        tag: String?,
        priority: Int,
    ): Boolean = priority >= Log.WARN

    override fun log(
        priority: Int,
        tag: String?,
        message: String,
        t: Throwable?,
    ) {
        val crashlytics = FirebaseCrashlytics.getInstance()
        crashlytics.log("${tag.orEmpty()}: $message")
        if (t != null) {
            crashlytics.recordException(t)
        }
    }
}
