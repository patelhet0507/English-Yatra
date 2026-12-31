package com.example.core

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.example.MainActivity

/**
 * Isolated recovery screen running in its own `:crash` process.
 * Uses pure Android framework Views (zero Compose, zero Firebase, zero custom fonts)
 * so it can reliably render the exact error details even if app startup fails.
 */
class CrashFallbackActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val stored = CrashGuard.getLastCrashReport(this)
        val summary = intent?.getStringExtra(CrashGuard.EXTRA_SUMMARY)
            ?.takeIf { it.isNotBlank() }
            ?: stored?.summary
            ?: "Unknown startup error"
        val stack = intent?.getStringExtra(CrashGuard.EXTRA_STACK)
            ?.takeIf { it.isNotBlank() }
            ?: stored?.stackTrace
            ?: "No stack trace was captured."
        val deviceInfo = intent?.getStringExtra(CrashGuard.EXTRA_DEVICE)
            ?.takeIf { it.isNotBlank() }
            ?: CrashGuard.deviceBanner()
        val rapidLoop = intent?.getBooleanExtra(CrashGuard.EXTRA_RAPID_LOOP, false)
            ?: stored?.rapidLoop
            ?: false

        val fullReport = CrashGuard.formatFullReportText(
            summary = summary,
            stackTrace = stack,
            threadName = stored?.threadName ?: "main",
            timestampMs = stored?.timestampMs?.takeIf { it > 0L } ?: System.currentTimeMillis()
        )

        val parchmentBg = Color.parseColor("#F6F1E6")
        val cardBg = Color.parseColor("#FFFCF5")
        val borderStroke = Color.parseColor("#DDD4C1")
        val pine = Color.parseColor("#18453A")
        val ink = Color.parseColor("#1E2722")
        val mutedInk = Color.parseColor("#626C64")
        val brick = Color.parseColor("#A63F3B")
        val brickBg = Color.parseColor("#F7E2E0")
        val codeBg = Color.parseColor("#EEE7D7")

        val root = ScrollView(this).apply {
            setBackgroundColor(parchmentBg)
            isFillViewport = true
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padH = dp(20)
            val padTop = dp(48)
            val padBottom = dp(28)
            setPadding(padH, padTop, padH, padBottom)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val badge = TextView(this).apply {
            text = if (rapidLoop) "REPEATED STARTUP ERROR" else "APP RECOVERY"
            setTextColor(brick)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            letterSpacing = 0.08f
            background = roundedDrawable(brickBg, dp(8), Color.TRANSPARENT, 0)
            setPadding(dp(10), dp(6), dp(10), dp(6))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val title = TextView(this).apply {
            text = "English Yatra paused unexpectedly"
            setTextColor(ink)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
            typeface = Typeface.SERIF
            setPadding(0, dp(14), 0, dp(6))
        }

        val subtitle = TextView(this).apply {
            text = "એપ અચાનક બંધ થઈ ગઈ. નીચેની વિગત કૉપી કરીને મોકલો અથવા ફરી શરૂ કરો."
            setTextColor(mutedInk)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setLineSpacing(dp(3).toFloat(), 1f)
            setPadding(0, 0, 0, dp(16))
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedDrawable(cardBg, dp(16), borderStroke, dp(1))
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val deviceLabel = TextView(this).apply {
            text = deviceInfo
            setTextColor(mutedInk)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(0, 0, 0, dp(10))
        }

        val errorSummaryView = TextView(this).apply {
            text = summary
            setTextColor(brick)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            setTextIsSelectable(true)
            setPadding(0, 0, 0, dp(12))
        }

        val stackBox = TextView(this).apply {
            text = stack
            setTextColor(ink)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            background = roundedDrawable(codeBg, dp(10), borderStroke, dp(1))
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        card.addView(deviceLabel)
        card.addView(errorSummaryView)
        card.addView(stackBox)

        val copyBtn = Button(this).apply {
            text = "Copy error details"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            minHeight = dp(52)
            background = roundedDrawable(pine, dp(14), Color.TRANSPARENT, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(18)
            }
            setOnClickListener {
                copyToClipboard(fullReport)
            }
        }

        val restartBtn = Button(this).apply {
            text = "Restart English Yatra"
            isAllCaps = false
            setTextColor(pine)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            minHeight = dp(52)
            background = roundedDrawable(cardBg, dp(14), pine, dp(1))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(10)
            }
            setOnClickListener {
                CrashGuard.clearLastCrashLoopFlag(this@CrashFallbackActivity)
                val restartIntent = Intent(this@CrashFallbackActivity, MainActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                    )
                }
                startActivity(restartIntent)
                finish()
            }
        }

        val tipText = TextView(this).apply {
            text = if (rapidLoop) {
                "Tip: The app crashed right after launching again. Tap \"Copy error details\" and share it so this exact error can be fixed."
            } else {
                "Tip: Tap \"Copy error details\" and paste it in chat so we can fix the exact issue on your phone."
            }
            setTextColor(mutedInk)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(14), dp(8), 0)
        }

        container.addView(badge)
        container.addView(title)
        container.addView(subtitle)
        container.addView(card)
        container.addView(copyBtn)
        container.addView(restartBtn)
        container.addView(tipText)

        root.addView(container)
        setContentView(root)
    }

    private fun copyToClipboard(text: String) {
        val ok = runCatching {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("English Yatra Crash Report", text))
            clipboard != null
        }.getOrDefault(false)
        Toast.makeText(
            this,
            if (ok) "Crash report copied to clipboard" else "Could not access clipboard",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun roundedDrawable(fill: Int, radiusPx: Int, strokeColor: Int, strokeWidthPx: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fill)
            cornerRadius = radiusPx.toFloat()
            if (strokeWidthPx > 0) {
                setStroke(strokeWidthPx, strokeColor)
            }
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
