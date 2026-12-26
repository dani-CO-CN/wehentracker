package io.github.dani_co_cn.wehentracker;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.format.DateUtils;
import android.view.View;
import android.widget.RemoteViews;

/** Widget for home and lock screen: running time, averages and a start/end button. */
public final class WidgetProvider extends AppWidgetProvider {
    private static final int STATS_MIN_HEIGHT_DP = 145;

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) manager.updateAppWidget(id, views(context, manager, id));
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id,
            Bundle options) {
        manager.updateAppWidget(id, views(context, manager, id));
    }

    static void update(Context context) {
        AppWidgetManager manager = context.getSystemService(AppWidgetManager.class);
        if (manager == null) return; // device without widgets
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, WidgetProvider.class));
        for (int id : ids) manager.updateAppWidget(id, views(context, manager, id));
    }

    private static RemoteViews views(Context context, AppWidgetManager manager, int id) {
        LogStore.Last last = LogStore.last(context);
        boolean running = last != null && last.running();
        Context texts = TimerNotification.localized(context);

        RemoteViews views = new RemoteViews(context.getPackageName(),
                running ? R.layout.widget_running : R.layout.widget);
        views.setTextViewText(R.id.widget_state, texts.getString(
                running ? R.string.running : last != null ? R.string.rest : R.string.ready));
        views.setTextViewText(R.id.widget_button,
                texts.getString(running ? R.string.stop : R.string.start));

        // The widget chronometer counts from boot time, not from wall-clock time.
        long since = last == null ? System.currentTimeMillis() : running ? last.start : last.end;
        long base = SystemClock.elapsedRealtime() - (System.currentTimeMillis() - since);
        views.setChronometer(R.id.widget_time, base, null, last != null);

        LogStore.Averages averages = LogStore.averages(context);
        views.setTextViewText(R.id.widget_interval, format(texts, averages.interval));
        views.setTextViewText(R.id.widget_duration, format(texts, averages.duration));
        views.setTextViewText(R.id.widget_rest, format(texts, averages.rest));
        views.setTextViewText(R.id.widget_interval_label, texts.getString(R.string.avg_interval));
        views.setTextViewText(R.id.widget_duration_label, texts.getString(R.string.avg_duration));
        views.setTextViewText(R.id.widget_rest_label, texts.getString(R.string.avg_rest));
        // In portrait the widget is as tall as the maximum height. Too low: keep the button usable.
        int height = manager.getAppWidgetOptions(id)
                .getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
        views.setViewVisibility(R.id.widget_stats,
                height > 0 && height < STATS_MIN_HEIGHT_DP ? View.GONE : View.VISIBLE);

        views.setOnClickPendingIntent(R.id.widget_button, ToggleReceiver.intent(context, running));
        views.setOnClickPendingIntent(android.R.id.background, PendingIntent.getActivity(context, 0,
                new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        return views;
    }

    /** Same format as on the page: "52 s", "5:20" or "1:05:20". */
    private static String format(Context texts, long ms) {
        if (ms < 0) return texts.getString(R.string.no_value);
        long seconds = Math.round(ms / 1000.0);
        return seconds < 60 ? seconds + " s" : DateUtils.formatElapsedTime(seconds)
                .replaceFirst("^0", "");
    }
}
