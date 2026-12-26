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

    /** Averages of the latest contractions in milliseconds, -1 where there is no data yet. */
    static final class Averages {
        final long interval;
        final long duration;
        final long rest;

        Averages(long interval, long duration, long rest) {
            this.interval = interval;
            this.duration = duration;
            this.rest = rest;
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

    /** Averages of the latest three values each, like the current trend on the page. */
    static Averages averages(Context context) {
        long[] sum = new long[3];
        int[] count = new int[3];
        try {
            JSONArray log = new JSONArray(load(context));
            for (int i = log.length() - 1; i >= 0; i--) {
                JSONObject item = log.getJSONObject(i);
                long start = item.getLong("s");
                if (!item.isNull("e")) add(sum, count, 1, item.getLong("e") - start);
                if (i == 0) break;
                JSONObject before = log.getJSONObject(i - 1);
                add(sum, count, 0, start - before.getLong("s"));
                if (!before.isNull("e")) add(sum, count, 2, start - before.getLong("e"));
            }
        } catch (JSONException e) {
            return new Averages(-1, -1, -1);
        }
        return new Averages(average(sum[0], count[0]), average(sum[1], count[1]),
                average(sum[2], count[2]));
    }

    private static void add(long[] sum, int[] count, int index, long value) {
        if (count[index] == 3) return;
        sum[index] += value;
        count[index]++;
    }

    private static long average(long sum, int count) {
        return count == 0 ? -1 : sum / count;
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
