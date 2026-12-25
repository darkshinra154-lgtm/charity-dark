package com.example.whatsapp.util

import android.content.Context
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CrashReporter {
    private const val TAG = "CrashReporter"
    private const val PREFS_NAME = "crash_log"
    private const val KEY_LAST_CRASH = "last_crash_trace"

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        installed = true
        val appContext = context.applicationContext
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                saveCrash(appContext, thread.name, throwable)
            } catch (ignored: Throwable) {
                Log.e(TAG, "Failed to persist crash report", ignored)
            } finally {
                previousHandler?.uncaughtException(thread, throwable)
            }
        }
    }

    private fun saveCrash(context: Context, threadName: String, throwable: Throwable) {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val report = buildString {
            appendLine("Time: $timestamp")
            appendLine("Thread: $threadName")
            var current: Throwable? = throwable
            var depth = 0
            while (current != null && depth < 4) {
                val label = if (depth == 0) "Exception" else "Caused by"
                appendLine("$label: ${current.javaClass.name}: ${current.message}")
                current.stackTrace.take(18).forEach { frame ->
                    appendLine("  at $frame")
                }
                current = current.cause
                depth++
            }
        }
        // Use commit() so the report is flushed before the process dies.
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_CRASH, report)
            .commit()
    }

    fun getLastCrash(context: Context): String? {
        return try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LAST_CRASH, null)
                ?.takeIf { it.isNotBlank() }
        } catch (_: Throwable) {
            null
        }
    }

    fun clearLastCrash(context: Context) {
        try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_LAST_CRASH)
                .apply()
        } catch (_: Throwable) {
            // Ignore cleanup failure
        }
    }
}
