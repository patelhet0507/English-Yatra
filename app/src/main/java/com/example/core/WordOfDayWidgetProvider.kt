package com.example.core

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.curriculum.VocabularyCatalog

class WordOfDayWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_QUIZ_ANSWER = "com.example.core.ACTION_WIDGET_QUIZ_ANSWER"
        private const val EXTRA_OPTION_TEXT = "extra_option_text"
        private const val EXTRA_CORRECT_TEXT = "extra_correct_text"
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_QUIZ_ANSWER) {
            runCatching {
                val chosen = intent.getStringExtra(EXTRA_OPTION_TEXT).orEmpty()
                val correct = intent.getStringExtra(EXTRA_CORRECT_TEXT).orEmpty()
                val isCorrect = chosen.isNotBlank() && chosen == correct
                val feedback = if (isCorrect) "✓ Correct! $correct" else "✗ Answer: $correct"
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, WordOfDayWidgetProvider::class.java))
                ids.forEach { widgetId ->
                    updateWidgetView(context, manager, widgetId, feedbackOverride = feedback)
                }
            }
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        runCatching {
            appWidgetIds.forEach { widgetId ->
                updateWidgetView(context, appWidgetManager, widgetId, feedbackOverride = null)
            }
        }
    }

    private fun updateWidgetView(
        context: Context,
        appWidgetManager: AppWidgetManager,
        widgetId: Int,
        feedbackOverride: String?
    ) {
        val words = VocabularyCatalog.allWords
        if (words.isEmpty()) return
        val dayIdx = DateUtils.dayOfYear()
        val dailyWord = words[dayIdx % words.size]
        val distractor = words[(dayIdx + 7) % words.size].takeIf { it.word != dailyWord.word }
            ?: words[(dayIdx + 1) % words.size]

        val optAFirst = (dayIdx % 2 == 0)
        val optA = if (optAFirst) dailyWord.gujarati else distractor.gujarati
        val optB = if (optAFirst) distractor.gujarati else dailyWord.gujarati

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            context,
            widgetId * 10,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val piA = PendingIntent.getBroadcast(
            context,
            widgetId * 10 + 1,
            Intent(context, WordOfDayWidgetProvider::class.java).apply {
                action = ACTION_QUIZ_ANSWER
                putExtra(EXTRA_OPTION_TEXT, optA)
                putExtra(EXTRA_CORRECT_TEXT, dailyWord.gujarati)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val piB = PendingIntent.getBroadcast(
            context,
            widgetId * 10 + 2,
            Intent(context, WordOfDayWidgetProvider::class.java).apply {
                action = ACTION_QUIZ_ANSWER
                putExtra(EXTRA_OPTION_TEXT, optB)
                putExtra(EXTRA_CORRECT_TEXT, dailyWord.gujarati)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val statusLine = feedbackOverride ?: "Quick quiz: tap meaning of '${dailyWord.word}'"

        val views = RemoteViews(context.packageName, R.layout.widget_word_of_day).apply {
            setTextViewText(R.id.widget_word, dailyWord.word)
            setTextViewText(R.id.widget_gujarati, dailyWord.gujarati)
            setTextViewText(R.id.widget_pronunciation, dailyWord.pronunciation)
            setTextViewText(R.id.widget_quiz_prompt, statusLine)
            setTextViewText(R.id.widget_quiz_btn_a, optA)
            setTextViewText(R.id.widget_quiz_btn_b, optB)
            setOnClickPendingIntent(R.id.widget_root, openPi)
            setOnClickPendingIntent(R.id.widget_quiz_btn_a, piA)
            setOnClickPendingIntent(R.id.widget_quiz_btn_b, piB)
        }
        appWidgetManager.updateAppWidget(widgetId, views)
    }
}
