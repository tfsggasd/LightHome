package com.mini.lighthome;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    static final String FILE = "light_home";

    static final String KEY_ICON_SIZE = "icon_size";
    static final String KEY_COLUMNS = "columns";
    static final String KEY_SHOW_WALLPAPER = "show_wallpaper";
    static final String KEY_WALLPAPER_DIM = "wallpaper_dim";
    static final String KEY_MD3 = "md3";
    static final String KEY_MONET = "monet";
    static final String KEY_ICON_PACK = "icon_pack";
    static final String KEY_ICON_PACK_LABEL = "icon_pack_label";

    static final int MIN_ICON_SIZE = 40;
    static final int MAX_ICON_SIZE = 80;
    static final int DEFAULT_ICON_SIZE = 56;

    static final int MIN_COLUMNS = 4;
    static final int MAX_COLUMNS = 8;
    static final int DEFAULT_COLUMNS = 0; // 0 means automatic

    static final int MAX_WALLPAPER_DIM = 80;
    static final int DEFAULT_WALLPAPER_DIM = 50;

    private Prefs() {
    }

    static SharedPreferences get(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    static int autoColumns(Context context) {
        float widthDp = context.getResources().getDisplayMetrics().widthPixels
                / context.getResources().getDisplayMetrics().density;
        int columns = (int) (widthDp / 88f);
        return clamp(columns, MIN_COLUMNS, MAX_COLUMNS);
    }

    static int effectiveColumns(Context context, int preference) {
        if (preference == 0) {
            return autoColumns(context);
        }
        return clamp(preference, MIN_COLUMNS, MAX_COLUMNS);
    }
}
