package io.github.dani_co_cn.wehentracker;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * The log in the same format as on the website: a JSON array of {s, e} with start and end in
 * milliseconds. e is null while a contraction is running.
 */
final class LogStore {
    private static final String KEY_LOG = "wehentracker.v1";
    private static final String KEY_LANG = "wehentracker.lang";

    /** The latest contraction. end is 0 while it is running. */
    static final class Last {
        final long start;
        final long end;

        Last(long start, long end) {
            this.start = start;
            this.end = end;
        }

        boolean running() {
            return end == 0;
        }
    }

    private LogStore() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("log", Context.MODE_PRIVATE);
    }

    static synchronized String load(Context context) {
        return prefs(context).getString(KEY_LOG, "[]");
    }

    /** Writes to disk right away, so nothing is lost when Android ends the app. */
    static synchronized boolean save(Context context, String json) {
        return prefs(context).edit().putString(KEY_LOG, json).commit();
    }

    /** The latest contraction, or null if the log is empty. */
    static Last last(Context context) {
        try {
            JSONArray log = new JSONArray(load(context));
            if (log.length() == 0) return null;
            JSONObject last = log.getJSONObject(log.length() - 1);
            return new Last(last.getLong("s"), last.isNull("e") ? 0 : last.getLong("e"));
        } catch (JSONException e) {
            return null;
        }
    }

    /**
     * Ends the running contraction or starts a new one. Does nothing if the state has changed
     * since the button was drawn (double tap).
     */
    static synchronized boolean toggle(Context context, boolean expectRunning, long now) {
        try {
            JSONArray log = new JSONArray(load(context));
            JSONObject last = log.length() == 0 ? null : log.getJSONObject(log.length() - 1);
            boolean running = last != null && last.isNull("e");
            if (running != expectRunning) return false;
            if (running) {
                last.put("e", now);
            } else {
                log.put(new JSONObject().put("s", now).put("e", JSONObject.NULL));
            }
            return save(context, log.toString());
        } catch (JSONException e) {
            return false;
        }
    }

    /** The chosen language, otherwise that of the device (German or English). */
    static String lang(Context context) {
        String lang = prefs(context).getString(KEY_LANG, null);
        return lang != null ? lang : context.getString(R.string.lang);
    }

    static void setLang(Context context, String lang) {
        prefs(context).edit().putString(KEY_LANG, "de".equals(lang) ? "de" : "en").apply();
    }
}
