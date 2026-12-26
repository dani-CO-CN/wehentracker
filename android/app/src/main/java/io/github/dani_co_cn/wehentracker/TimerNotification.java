package io.github.dani_co_cn.wehentracker;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;

import java.util.Locale;
import java.util.StringJoiner;

/**
 * Silent notification with a running stopwatch and a button for the next contraction. Android
 * keeps the clock running by itself, so the app does not have to stay in the background.
 */
final class TimerNotification {
    private static final String CHANNEL = "timer";
    private static final int ID = 1;
    /** The rest display disappears by itself this long after the last contraction. */
    private static final long REST_VISIBLE_MS = 3 * 60 * 60 * 1000L;

    private TimerNotification() {}

    static void update(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        LogStore.Last last = LogStore.last(context);
        long now = System.currentTimeMillis();
        long restLeft = last == null ? 0 : last.end + REST_VISIBLE_MS - now;
        if (last == null || (!last.running() && restLeft <= 0)) {
            manager.cancel(ID);
            return;
        }

        Context texts = localized(context);
        NotificationChannel channel = new NotificationChannel(
                CHANNEL, texts.getString(R.string.channel), NotificationManager.IMPORTANCE_LOW);
        channel.setShowBadge(false);
        manager.createNotificationChannel(channel);

        boolean running = last.running();
        PendingIntent open = PendingIntent.getActivity(context, 0,
                new Intent(context, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent toggle = ToggleReceiver.intent(context, running);

        Notification.Builder builder = new Notification.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(context.getColor(running ? R.color.rose : R.color.teal))
                .setContentTitle(texts.getString(running ? R.string.running : R.string.rest))
                .setContentIntent(open)
                .setWhen(running ? last.start : last.end)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(Notification.CATEGORY_STATUS)
                .addAction(new Notification.Action.Builder(null,
                        texts.getString(running ? R.string.stop : R.string.start), toggle).build());
        if (!running) builder.setTimeoutAfter(restLeft);
        addAverages(builder, texts, LogStore.averages(context));
        manager.notify(ID, builder.build());
    }

    /** One short line when collapsed, one line per value when expanded. Skips missing values. */
    private static void addAverages(Notification.Builder builder, Context texts,
            LogStore.Averages averages) {
        long[] values = {averages.interval, averages.duration, averages.rest};
        int[] brief = {R.string.brief_interval, R.string.brief_duration, R.string.brief_rest};
        int[] full = {R.string.avg_interval, R.string.avg_duration, R.string.avg_rest};
        StringJoiner line = new StringJoiner(" · ");
        StringJoiner lines = new StringJoiner("\n");
        for (int i = 0; i < values.length; i++) {
            if (values[i] < 0) continue;
            String value = WidgetProvider.format(texts, values[i]);
            line.add(texts.getString(brief[i], value));
            lines.add(texts.getString(full[i]) + ": " + value);
        }
        if (line.length() == 0) return;
        builder.setContentText(line.toString())
                .setStyle(new Notification.BigTextStyle().bigText(lines.toString()));
    }

    /** Texts in the language chosen in the app. */
    static Context localized(Context context) {
        Configuration config = new Configuration(context.getResources().getConfiguration());
        config.setLocale(Locale.forLanguageTag(LogStore.lang(context)));
        return context.createConfigurationContext(config);
    }
}
