package com.example.iaulostfound;

import android.content.Context;
import android.content.SharedPreferences;


public final class AppPreferences {

    private AppPreferences() {}

    public static final int NO_AREA = -1;

    private static final String FILE = "iau_lost_found_prefs";
    private static final String KEY_CAMPUS_AREA_INDEX = "campus_area_index";

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static int getCampusAreaIndex(Context context) {
        return prefs(context).getInt(KEY_CAMPUS_AREA_INDEX, NO_AREA);
    }

    public static void setCampusAreaIndex(Context context, int index) {
        prefs(context).edit().putInt(KEY_CAMPUS_AREA_INDEX, index).apply();
    }

    public static void reset(Context context) {
        prefs(context).edit().clear().apply();
    }
}
