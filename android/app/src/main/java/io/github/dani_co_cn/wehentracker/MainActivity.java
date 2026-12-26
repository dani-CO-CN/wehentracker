package io.github.dani_co_cn.wehentracker;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.HapticFeedbackConstants;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.lang.ref.WeakReference;

/** Shows the bundled index.html and connects it to storage, notification and sharing. */
public final class MainActivity extends Activity {
    private static WeakReference<MainActivity> current = new WeakReference<>(null);

    private WebView web;
    private boolean dialogOpen;
    /** An OnBackInvokedCallback, which only exists since Android 13. */
    private Object backCallback;

    /** After a change from outside: the page reloads the stored log on "focus". */
    static void refresh() {
        MainActivity activity = current.get();
        if (activity != null && activity.web != null) {
            activity.web.evaluateJavascript("window.dispatchEvent(new Event('focus'))", null);
        }
    }

    /** Brings notification and widget in line with the stored log. */
    static void updateOutside(Context context) {
        TimerNotification.update(context);
        WidgetProvider.update(context);
    }

    @Override
    @SuppressLint({"SetJavaScriptEnabled", "AddJavascriptInterface"})
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        FrameLayout root = new FrameLayout(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                Insets bars = insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return WindowInsets.CONSUMED;
            });
        } else {
            root.setFitsSystemWindows(true);
        }

        web = new WebView(this);
        web.setBackgroundColor(getColor(R.color.background));
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        // Only the bundled page is ever loaded, see shouldOverrideUrlLoading.
        web.addJavascriptInterface(new Bridge(), "AndroidApp");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }

            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                recreate();
                return true;
            }
        });
        root.addView(web);
        setContentView(root);
        web.loadUrl("file:///android_asset/index.html");
        current = new WeakReference<>(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        refresh();
        updateOutside(this);
    }

    @Override
    protected void onPause() {
        web.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (current.get() == this) current = new WeakReference<>(null);
        ((FrameLayout) web.getParent()).removeView(web);
        web.destroy();
        web = null;
        super.onDestroy();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        updateOutside(this);
    }

    /** Before Android 13. Later versions use the callback from setDialogOpen. */
    @Override
    @SuppressLint("GestureBackNavigation")
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (dialogOpen) closeDialog();
        else super.onBackPressed();
    }

    private void closeDialog() {
        web.evaluateJavascript("document.getElementById('no').click()", null);
    }

    private void setDialogOpen(boolean open) {
        if (open == dialogOpen) return;
        dialogOpen = open;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        if (open) {
            OnBackInvokedCallback callback = this::closeDialog;
            backCallback = callback;
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
        } else {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                    (OnBackInvokedCallback) backCallback);
        }
    }

    /**
     * Asks when a contraction starts, so its time shows right after "Allow". Android asks at most
     * twice.
     */
    private void askForNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) return;
        LogStore.Last last = LogStore.last(this);
        if (last != null && last.running()) {
            requestPermissions(new String[] {Manifest.permission.POST_NOTIFICATIONS}, 0);
        }
    }

    /** window.AndroidApp in index.html. Calls do not arrive on the UI thread. */
    private final class Bridge {
        @JavascriptInterface
        public String load() {
            return LogStore.load(MainActivity.this);
        }

        @JavascriptInterface
        public boolean save(String json) {
            boolean saved = LogStore.save(MainActivity.this, json);
            runOnUiThread(() -> {
                updateOutside(MainActivity.this);
                askForNotifications();
            });
            return saved;
        }

        @JavascriptInterface
        public String getLang() {
            return LogStore.lang(MainActivity.this);
        }

        @JavascriptInterface
        public void setLang(String lang) {
            LogStore.setLang(MainActivity.this, lang);
            runOnUiThread(() -> updateOutside(MainActivity.this));
        }

        @JavascriptInterface
        public void share(String text) {
            Intent send = new Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, text);
            String title = TimerNotification.localized(MainActivity.this).getString(R.string.share);
            runOnUiThread(() -> startActivity(Intent.createChooser(send, title)));
        }

        @JavascriptInterface
        public void tap() {
            runOnUiThread(() -> {
                if (web != null) web.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            });
        }

        @JavascriptInterface
        public void keepScreenOn(boolean on) {
            runOnUiThread(() -> {
                if (web != null) web.setKeepScreenOn(on);
            });
        }

        @JavascriptInterface
        public void setDialogOpen(boolean open) {
            runOnUiThread(() -> MainActivity.this.setDialogOpen(open));
        }
    }
}
