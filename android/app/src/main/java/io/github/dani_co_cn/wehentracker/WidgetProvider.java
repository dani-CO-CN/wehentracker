package io.github.dani_co_cn.wehentracker;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.widget.RemoteViews;

/** Widget for home and lock screen: running time and a start/end button. */
public final class WidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        manager.updateAppWidget(ids, views(context));
    }

    static void update(Context context) {
        AppWidgetManager manager = context.getSystemService(AppWidgetManager.class);
        if (manager == null) return; // device without widgets
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, WidgetProvider.class));
        if (ids.length > 0) manager.updateAppWidget(ids, views(context));
    }

    private static RemoteViews views(Context context) {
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

        views.setOnClickPendingIntent(R.id.widget_button, ToggleReceiver.intent(context, running));
        views.setOnClickPendingIntent(android.R.id.background, PendingIntent.getActivity(context, 0,
                new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE));
        return views;
    }
}
