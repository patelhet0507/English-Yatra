package com.example.core

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Looper
import android.os.Process
import android.util.Log
import com.example.BuildConfig
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.exitProcess

/**
 * Lightweight, zero-dependency global crash handler.
 * - Captures uncaught exceptions before Android terminates the app silently.
 * - Persists the full stack trace synchronously so it survives process death.
 * - Absorbs non-fatal background-thread exceptions (e.g. third-party SDK threads)
 *   so background hiccups cannot kill the learner's session on launch.
 * - For fatal main-thread crashes, opens [CrashFallbackActivity] in an isolated
 *   `:crash` process with Copy Error & Restart controls and a rapid-loop guard.
 */
object CrashGuard {
    private const val TAG = "YatraCrashGuard"
    private const val PREFS_NAME = "yatra_crash_guard"
    private const val KEY_SUMMARY = "last_crash_summary"
    private const val KEY_STACK = "last_crash_stack"
    private const val KEY_TIME_MS = "last_crash_time_ms"
    private const val KEY_THREAD = "last_crash_thread"
    private const val KEY_RAPID_LOOP = "last_crash_rapid_loop"
    private const val CRASH_FILE_NAME = "last_crash.txt"
    private const val RAPID_LOOP_WINDOW_MS = 5_000L
    private const val MAX_STACK_CHARS = 12_000

    const val EXTRA_SUMMARY = "extra_crash_summary"
    const val EXTRA_STACK = "extra_crash_stack"
    const val EXTRA_DEVICE = "extra_crash_device"
    const val EXTRA_RAPID_LOOP = "extra_crash_rapid_loop"

    private val installed = AtomicBoolean(false)
    @Volatile
    private var handlingCrash = false
    @Volatile
    private var defaultHandler: Thread.UncaughtExceptionHandler? = null

    data class CrashReport(
        val summary: String,
        val stackTrace: String,
        val threadName: String,
        val timestampMs: Long,
        val rapidLoop: Boolean
    )

    fun isCrashProcess(context: Context): Boolean {
        return runCatching {
            val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                android.app.Application.getProcessName()
            } else {
                val pid = Process.myPid()
                val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                am?.runningAppProcesses?.firstOrNull { it.pid == pid }?.processName
            }
            processName?.endsWith(":crash") == true
        }.getOrDefault(false)
    }

    fun install(context: Context) {
        val appContext = context.applicationContext ?: context
        if (isCrashProcess(appContext)) return
        if (!installed.compareAndSet(false, true)) return

        defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            handleUncaught(appContext, thread, throwable)
        }
    }

    private fun handleUncaught(context: Context, thread: Thread, throwable: Throwable) {
        // Never intercept JVM-fatal errors like OutOfMemoryError.
        if (throwable is VirtualMachineError && throwable !is StackOverflowError) {
            defaultHandler?.uncaughtException(thread, throwable)
            return
        }

        val report = buildAndPersistReport(context, thread, throwable)
        val isMainThread = runCatching {
            thread === Looper.getMainLooper().thread
        }.getOrDefault(true)

        Log.e(
            TAG,
            "Uncaught exception on thread '${thread.name}' (main=$isMainThread): ${report.summary}",
            throwable
        )

        // Keep the UI running if a non-UI background library thread crashes unexpectedly.
        if (!isMainThread) {
            return
        }

        if (handlingCrash) {
            Process.killProcess(Process.myPid())
            exitProcess(10)
        }
        handlingCrash = true

        val launched = runCatching {
            val intent = Intent(context, CrashFallbackActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK or
                        Intent.FLAG_ACTIVITY_NO_ANIMATION
                )
                putExtra(EXTRA_SUMMARY, report.summary)
                putExtra(EXTRA_STACK, report.stackTrace)
                putExtra(EXTRA_DEVICE, deviceBanner())
                putExtra(EXTRA_RAPID_LOOP, report.rapidLoop)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)

        if (!launched) {
            defaultHandler?.uncaughtException(thread, throwable)
        }

        // Small grace period so the synchronous startActivity binder call completes.
        runCatching { Thread.sleep(150L) }
        Process.killProcess(Process.myPid())
        exitProcess(10)
    }

    private fun buildAndPersistReport(
        context: Context,
        thread: Thread,
        throwable: Throwable
    ): CrashReport {
        val now = System.currentTimeMillis()
        val summary = buildString {
            append(throwable.javaClass.name)
            val msg = throwable.message?.trim()
            if (!msg.isNullOrBlank()) {
                append(": ")
                append(msg.take(400))
            }
        }
        val stackTrace = runCatching {
            val sw = StringWriter()
            val pw = PrintWriter(sw)
            throwable.printStackTrace(pw)
            pw.flush()
            sw.toString().take(MAX_STACK_CHARS)
        }.getOrDefault(throwable.toString())

        var rapidLoop = false
        runCatching {
            val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val prevTime = sp.getLong(KEY_TIME_MS, 0L)
            rapidLoop = prevTime > 0L && (now - prevTime) in 0L..RAPID_LOOP_WINDOW_MS
            sp.edit()
                .putString(KEY_SUMMARY, summary)
                .putString(KEY_STACK, stackTrace)
                .putString(KEY_THREAD, thread.name)
                .putLong(KEY_TIME_MS, now)
                .putBoolean(KEY_RAPID_LOOP, rapidLoop)
                .commit()
        }

        runCatching {
            val header = formatFullReportText(summary, stackTrace, thread.name, now)
            File(context.filesDir, CRASH_FILE_NAME).writeText(header)
        }

        return CrashReport(
            summary = summary,
            stackTrace = stackTrace,
            threadName = thread.name,
            timestampMs = now,
            rapidLoop = rapidLoop
        )
    }

    fun getLastCrashReport(context: Context): CrashReport? {
        return runCatching {
            val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val summary = sp.getString(KEY_SUMMARY, null)?.takeIf { it.isNotBlank() } ?: return null
            val stack = sp.getString(KEY_STACK, "").orEmpty()
            val thread = sp.getString(KEY_THREAD, "unknown").orEmpty()
            val ts = sp.getLong(KEY_TIME_MS, 0L)
            val rapid = sp.getBoolean(KEY_RAPID_LOOP, false)
            CrashReport(summary, stack, thread, ts, rapid)
        }.getOrNull()
    }

    fun clearLastCrashLoopFlag(context: Context) {
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(KEY_TIME_MS, 0L)
                .putBoolean(KEY_RAPID_LOOP, false)
                .commit()
        }
    }

    fun deviceBanner(): String {
        val buildType = if (BuildConfig.DEBUG) "DEBUG" else "RELEASE"
        return "English Yatra v${BuildConfig.VERSION_NAME} (#${BuildConfig.VERSION_CODE}, $buildType) • " +
            "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) • " +
            "${Build.MANUFACTURER} ${Build.MODEL}"
    }

    fun formatFullReportText(
        summary: String,
        stackTrace: String,
        threadName: String = "main",
        timestampMs: Long = System.currentTimeMillis()
    ): String {
        val timeStr = runCatching {
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(timestampMs))
        }.getOrDefault(timestampMs.toString())
        return buildString {
            appendLine("=== English Yatra Crash Report ===")
            appendLine("Time: $timeStr")
            appendLine("Device: ${deviceBanner()}")
            appendLine("Thread: $threadName")
            appendLine("Error: $summary")
            appendLine()
            appendLine(stackTrace)
        }
    }
}
