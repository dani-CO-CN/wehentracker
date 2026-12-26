package io.github.dani_co_cn.wehentracker;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Button in notification and widget: contraction starts or ends. */
public final class ToggleReceiver extends BroadcastReceiver {
    private static final String EXTRA_RUNNING = "running";

    /** running is the state the button currently shows. */
    static PendingIntent intent(Context context, boolean running) {
        Intent intent = new Intent(context, ToggleReceiver.class).putExtra(EXTRA_RUNNING, running);
        // One request code per state, so an old button still on screen keeps its state
        return PendingIntent.getBroadcast(context, running ? 1 : 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        LogStore.toggle(context, intent.getBooleanExtra(EXTRA_RUNNING, false),
                System.currentTimeMillis());
        MainActivity.updateOutside(context);
        MainActivity.refresh();
    }
}
