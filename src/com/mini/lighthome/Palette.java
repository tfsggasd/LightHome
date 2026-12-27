package com.mini.lighthome;

import android.app.WallpaperManager;
import android.app.WallpaperColors;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Build;

final class Palette {
    final boolean md3;

    int primary;
    int onPrimary;
    int primaryContainer;
    int onPrimaryContainer;
    int surface;
    int surfaceContainer;
    int surfaceContainerHigh;
    int onSurface;
    int onSurfaceVariant;
    int outline;
    int background;
    int cardBackground;
    int dividerColor;
    int controlTint;
    int sectionColor;
    int scrimColor;
    int searchBg;
    int searchStroke;
    int searchIcon;
    int gearBg;
    int gearIcon;
    int chipBg;
    int chipText;
    int labelColor;
    int emptyColor;
    int hintColor;
    int cardCornerDp;
    int searchCornerDp;
    int searchHeightDp;
    int chipCornerDp;

    private Palette(boolean md3) {
        this.md3 = md3;
    }

    static Palette load(Context context, boolean md3, boolean monet) {
        Palette palette = new Palette(md3);
        if (md3) {
            palette.setMd3Defaults();
        } else {
            palette.setNormalDefaults();
        }
        if (monet) {
            if (!palette.applySystemColors(context)) {
                int seed = readWallpaperSeed(context);
                if (seed != 0) {
                    palette.applySeed(seed);
                }
            }
        }
        return palette;
    }

    private void setNormalDefaults() {
        primary = 0xFF3F7FFF;
        onPrimary = 0xFFFFFFFF;
        primaryContainer = 0xFF1B4A8C;
        onPrimaryContainer = 0xFFD6E3FF;
        surface = 0xFF0E1116;
        surfaceContainer = 0xFF171B22;
        surfaceContainerHigh = 0xFF222733;
        onSurface = 0xFFFFFFFF;
        onSurfaceVariant = 0xB8FFFFFF;
        outline = 0x33FFFFFF;
        background = 0xFF0E1116;
        cardBackground = 0xFF171B22;
        dividerColor = 0x1FFFFFFF;
        controlTint = primary;
        sectionColor = onSurfaceVariant;
        scrimColor = 0xFF0B0D12;
        searchBg = 0x1FFFFFFF;
        searchStroke = 0x26FFFFFF;
        searchIcon = 0x99FFFFFF;
        gearBg = 0x1AFFFFFF;
        gearIcon = 0xF2FFFFFF;
        chipBg = primary;
        chipText = onPrimary;
        labelColor = 0xFFFFFFFF;
        emptyColor = 0x99FFFFFF;
        hintColor = 0x80FFFFFF;
        cardCornerDp = 18;
        searchCornerDp = 23;
        searchHeightDp = 46;
        chipCornerDp = 18;
    }

    private void setMd3Defaults() {
        primary = 0xFFA8C7FA;
        onPrimary = 0xFF00315F;
        primaryContainer = 0xFF08427B;
        onPrimaryContainer = 0xFFD3E3FD;
        surface = 0xFF101419;
        surfaceContainer = 0xFF181C23;
        surfaceContainerHigh = 0xFF232832;
        onSurface = 0xFFE6E8EF;
        onSurfaceVariant = 0xFFC2C7D2;
        outline = 0xFF8A909C;
        background = surface;
        cardBackground = surfaceContainer;
        dividerColor = alpha(outline, 0.35f);
        controlTint = primary;
        sectionColor = primary;
        scrimColor = surface;
        searchBg = alpha(surfaceContainerHigh, 0.94f);
        searchStroke = 0;
        searchIcon = onSurfaceVariant;
        gearBg = alpha(primary, 0.14f);
        gearIcon = onSurfaceVariant;
        chipBg = primaryContainer;
        chipText = onPrimaryContainer;
        labelColor = onSurface;
        emptyColor = onSurfaceVariant;
        hintColor = alpha(onSurfaceVariant, 0.72f);
        cardCornerDp = 24;
        searchCornerDp = 28;
        searchHeightDp = 56;
        chipCornerDp = 20;
    }

    private boolean applySystemColors(Context context) {
        if (Build.VERSION.SDK_INT < 31) {
            return false;
        }
        try {
            Resources resources = context.getResources();
            int accent200 = resources.getColor(
                    android.R.color.system_accent1_200, context.getTheme());
            int accent700 = resources.getColor(
                    android.R.color.system_accent1_700, context.getTheme());
            int accent800 = resources.getColor(
                    android.R.color.system_accent1_800, context.getTheme());
            int accent100 = resources.getColor(
                    android.R.color.system_accent1_100, context.getTheme());
            int neutral900 = resources.getColor(
                    android.R.color.system_neutral1_900, context.getTheme());
            int neutral800 = resources.getColor(
                    android.R.color.system_neutral1_800, context.getTheme());
            int neutral700 = resources.getColor(
                    android.R.color.system_neutral1_700, context.getTheme());
            int neutral500 = resources.getColor(
                    android.R.color.system_neutral1_500, context.getTheme());
            int neutral300 = resources.getColor(
                    android.R.color.system_neutral1_300, context.getTheme());
            int neutral100 = resources.getColor(
                    android.R.color.system_neutral1_100, context.getTheme());

            if (md3) {
                primary = accent200;
                onPrimary = accent800;
                primaryContainer = accent700;
                onPrimaryContainer = accent100;
                surface = neutral900;
                surfaceContainer = neutral800;
                surfaceContainerHigh = neutral700;
                onSurface = neutral100;
                onSurfaceVariant = neutral300;
                outline = neutral500;
                background = surface;
                cardBackground = surfaceContainer;
                dividerColor = alpha(outline, 0.35f);
                controlTint = primary;
                sectionColor = primary;
                scrimColor = surface;
                searchBg = alpha(surfaceContainerHigh, 0.94f);
                searchStroke = 0;
                searchIcon = onSurfaceVariant;
                gearBg = alpha(primary, 0.14f);
                gearIcon = onSurfaceVariant;
                chipBg = primaryContainer;
                chipText = onPrimaryContainer;
                labelColor = onSurface;
                emptyColor = onSurfaceVariant;
                hintColor = alpha(onSurfaceVariant, 0.72f);
            } else {
                primary = accent700;
                onPrimary = contrastText(primary);
                primaryContainer = accent700;
                onPrimaryContainer = onPrimary;
                controlTint = primary;
                searchIcon = alpha(accent200, 0.95f);
                gearBg = alpha(primary, 0.18f);
                chipBg = primary;
                chipText = onPrimary;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void applySeed(int seed) {
        float[] hsv = new float[3];
        Color.colorToHSV(seed, hsv);
        float hue = hsv[0];
        float chroma = clamp(hsv[1], 0.06f, 0.85f);

        if (!md3) {
            int accent = hsv(hue, clamp(chroma * 0.9f, 0.32f, 0.85f), 0.70f);
            int lightAccent = hsv(hue, clamp(chroma * 0.75f, 0.20f, 0.62f), 0.95f);
            primary = accent;
            onPrimary = contrastText(accent);
            primaryContainer = accent;
            onPrimaryContainer = onPrimary;
            controlTint = accent;
            searchIcon = alpha(lightAccent, 0.95f);
            gearBg = alpha(accent, 0.18f);
            chipBg = accent;
            chipText = onPrimary;
            return;
        }

        float surfaceChroma = clamp(chroma * 0.12f, 0.02f, 0.10f);
        primary = hsv(hue, clamp(chroma * 0.75f, 0.08f, 0.72f), 0.92f);
        onPrimary = hsv(hue, clamp(chroma * 0.60f, 0.10f, 0.70f), 0.18f);
        primaryContainer = hsv(hue, clamp(chroma * 0.65f, 0.10f, 0.65f), 0.30f);
        onPrimaryContainer = hsv(hue, clamp(chroma * 0.45f, 0.06f, 0.45f), 0.94f);
        surface = hsv(hue, surfaceChroma, 0.08f);
        surfaceContainer = hsv(hue, surfaceChroma, 0.115f);
        surfaceContainerHigh = hsv(hue, surfaceChroma, 0.155f);
        onSurface = hsv(hue, clamp(chroma * 0.06f, 0.02f, 0.08f), 0.93f);
        onSurfaceVariant = hsv(hue, clamp(chroma * 0.08f, 0.03f, 0.10f), 0.78f);
        outline = hsv(hue, clamp(chroma * 0.10f, 0.03f, 0.12f), 0.55f);
        background = surface;
        cardBackground = surfaceContainer;
        dividerColor = alpha(outline, 0.35f);
        controlTint = primary;
        sectionColor = primary;
        scrimColor = surface;
        searchBg = alpha(surfaceContainerHigh, 0.94f);
        searchStroke = 0;
        searchIcon = onSurfaceVariant;
        gearBg = alpha(primary, 0.14f);
        gearIcon = onSurfaceVariant;
        chipBg = primaryContainer;
        chipText = onPrimaryContainer;
        labelColor = onSurface;
        emptyColor = onSurfaceVariant;
        hintColor = alpha(onSurfaceVariant, 0.72f);
    }

    private static int readWallpaperSeed(Context context) {
        if (Build.VERSION.SDK_INT < 27) {
            return 0;
        }
        try {
            WallpaperManager manager = WallpaperManager.getInstance(context);
            WallpaperColors colors = manager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM);
            if (colors != null && colors.getPrimaryColor() != null) {
                return colors.getPrimaryColor().toArgb();
            }
        } catch (Throwable ignored) {
            // Reading wallpaper colors can be blocked by an OEM; use the default palette.
        }
        return 0;
    }

    private static int hsv(float hue, float saturation, float value) {
        return Color.HSVToColor(new float[]{hue, saturation, value});
    }

    private static int contrastText(int color) {
        int y = (299 * Color.red(color) + 587 * Color.green(color) + 114 * Color.blue(color)) / 1000;
        return y > 150 ? 0xFF101419 : 0xFFFFFFFF;
    }

    static int alpha(int color, float alpha) {
        int a = Math.round(clamp(alpha, 0f, 1f) * 255f);
        return (color & 0x00FFFFFF) | (a << 24);
    }

    private static float clamp(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }
}
