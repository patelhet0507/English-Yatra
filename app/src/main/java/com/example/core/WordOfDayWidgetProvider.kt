package com.example.core

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.curriculum.VocabularyCatalog

class WordOfDayWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        runCatching {
            val words = VocabularyCatalog.allWords
            if (words.isEmpty()) return
            val dailyWord = words[DateUtils.dayOfYear() % words.size]

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_word_of_day).apply {
                    setTextViewText(R.id.widget_word, dailyWord.word)
                    setTextViewText(R.id.widget_gujarati, dailyWord.gujarati)
                    setTextViewText(R.id.widget_pronunciation, dailyWord.pronunciation)
                    setOnClickPendingIntent(R.id.widget_root, pi)
                }
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }
    }
}
