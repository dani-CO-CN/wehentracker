package io.github.dani_co_cn.wehentracker;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.app.Instrumentation;
import android.app.UiAutomation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;

import java.util.regex.Pattern;

/**
 * Goes through the app like a person would: start a contraction, allow notifications, end the
 * contraction from the notification. Plain Android classes only, no test library. The usual tools
 * wait until the screen stands still, which a running stopwatch prevents.
 */
public final class SmokeTest extends Instrumentation {
    private static final long TIMEOUT_MS = 40_000;

    private UiAutomation ui;

    @Override
    public void onCreate(Bundle arguments) {
        super.onCreate(arguments);
        start();
    }

    @Override
    public void onStart() {
        super.onStart();
        Bundle result = new Bundle();
        try {
            run();
            result.putString(REPORT_KEY_STREAMRESULT, "SMOKE TEST OK\n");
        } catch (Throwable e) {
            result.putString(REPORT_KEY_STREAMRESULT, "SMOKE TEST FAILED: " + e + "\n" + screen());
        }
        finish(Activity.RESULT_OK, result);
    }

    private void run() {
        ui = getUiAutomation();
        AccessibilityServiceInfo info = ui.getServiceInfo();
        info.flags |= AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
        ui.setServiceInfo(info);
        Context app = getTargetContext();

        open(app);
        click(".*Contraction starts.*");
        click("Allow");
        check(LogStore.last(app).running(), "start in the app is not stored");

        ui.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME);
        ui.performGlobalAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS);
        waitFor("Contraction");
        click("Contraction ends");
        waitFor("Contraction \\d+ s|Avg\\. duration: \\d+ s");
        check(!LogStore.last(app).running(), "end from the notification is not stored");

        click("Rest"); // the notification itself opens the app
        waitFor("Resting since .*");
    }

    private static void open(Context app) {
        app.startActivity(new Intent(app, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private AccessibilityNodeInfo waitFor(String text) {
        Pattern pattern = Pattern.compile(text);
        long end = SystemClock.uptimeMillis() + TIMEOUT_MS;
        while (SystemClock.uptimeMillis() < end) {
            for (AccessibilityWindowInfo window : ui.getWindows()) {
                AccessibilityNodeInfo found = find(window.getRoot(), pattern);
                if (found != null) return found;
            }
            SystemClock.sleep(300);
        }
        throw new AssertionError("not on screen: " + text);
    }

    /** Taps the middle of the element, like a finger. */
    private void click(String text) {
        waitFor(text);
        SystemClock.sleep(1000); // let animations end, then take the final position
        Rect at = new Rect();
        waitFor(text).getBoundsInScreen(at);
        long down = SystemClock.uptimeMillis();
        touch(down, MotionEvent.ACTION_DOWN, at);
        SystemClock.sleep(60);
        touch(down, MotionEvent.ACTION_UP, at);
        SystemClock.sleep(1500);
    }

    private void touch(long down, int action, Rect at) {
        MotionEvent event = MotionEvent.obtain(down, SystemClock.uptimeMillis(), action,
                at.centerX(), at.centerY(), 0);
        event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        check(ui.injectInputEvent(event, true), "touch not accepted at " + at);
        event.recycle();
    }

    private static AccessibilityNodeInfo find(AccessibilityNodeInfo node, Pattern pattern) {
        if (node == null) return null;
        if (node.isVisibleToUser() && node.getText() != null
                && pattern.matcher(node.getText()).matches()) return node;
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo found = find(node.getChild(i), pattern);
            if (found != null) return found;
        }
        return null;
    }

    /** All texts on screen, for the log of a failed run. */
    private String screen() {
        StringBuilder out = new StringBuilder();
        if (ui == null) return "";
        for (AccessibilityWindowInfo window : ui.getWindows()) {
            out.append("window ").append(window.getTitle()).append('\n');
            collect(window.getRoot(), out);
        }
        return out.toString();
    }

    private static void collect(AccessibilityNodeInfo node, StringBuilder out) {
        if (node == null) return;
        if (node.getText() != null) out.append("  ").append(node.getText()).append('\n');
        for (int i = 0; i < node.getChildCount(); i++) collect(node.getChild(i), out);
    }
}
