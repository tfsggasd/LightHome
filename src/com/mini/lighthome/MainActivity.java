package com.mini.lighthome;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.Collator;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends Activity {

    private final List<AppEntry> allApps = new ArrayList<>();
    private final List<AppEntry> visibleApps = new ArrayList<>();
    private final Collator collator = Collator.getInstance(Locale.getDefault());

    private PackageManager packageManager;
    private SharedPreferences prefs;
    private Palette palette;
    private IconPackManager iconPackManager;
    private String appliedIconPack = null;

    private View root;
    private GridView grid;
    private TextView emptyView;
    private EditText search;
    private FrameLayout searchContainer;
    private ImageButton settingsButton;
    private TextView clock;
    private TextView date;
    private TextView defaultButton;
    private AppAdapter adapter;
    private String query = "";

    private boolean showWallpaper = true;
    private int iconSizeDp = Prefs.DEFAULT_ICON_SIZE;
    private int columnsPref = Prefs.DEFAULT_COLUMNS;
    private int wallpaperDim = Prefs.DEFAULT_WALLPAPER_DIM;
    private boolean md3 = false;
    private boolean monet = false;
    private String iconPack = "";
    private int effectiveIconPx;

    private boolean appsLoaded = false;
    private boolean timeReceiverRegistered = false;
    private boolean wallpaperReceiverRegistered = false;
    private DateFormat timeFormat;
    private DateFormat dateFormat;

    private final BroadcastReceiver timeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateClock();
        }
    };

    private final BroadcastReceiver wallpaperReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (palette != null) {
                palette = Palette.load(MainActivity.this, md3, monet);
                applyAppearance();
            }
        }
    };

    private final BroadcastReceiver packageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent == null) {
                return;
            }
            if (Intent.ACTION_PACKAGE_REMOVED.equals(intent.getAction())
                    && intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                return;
            }
            // An icon pack may have been added, updated, or removed.
            iconPackManager = null;
            reloadApps();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        packageManager = getPackageManager();
        prefs = Prefs.get(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }

        setContentView(R.layout.activity_main);
        root = findViewById(R.id.root);
        clock = (TextView) findViewById(R.id.clock);
        date = (TextView) findViewById(R.id.date);
        defaultButton = (TextView) findViewById(R.id.default_button);
        searchContainer = (FrameLayout) findViewById(R.id.search_container);
        search = (EditText) findViewById(R.id.search);
        settingsButton = (ImageButton) findViewById(R.id.settings_button);
        grid = (GridView) findViewById(R.id.grid);
        emptyView = (TextView) findViewById(R.id.empty);

        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                view.setPadding(
                        view.getPaddingLeft(),
                        insets.getSystemWindowInsetTop(),
                        view.getPaddingRight(),
                        view.getPaddingBottom());
                return insets;
            }
        });
        root.requestApplyInsets();
        root.requestFocus();

        adapter = new AppAdapter();
        grid.setAdapter(adapter);
        grid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < visibleApps.size()) {
                    openApp(visibleApps.get(position));
                }
            }
        });
        grid.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < visibleApps.size()) {
                    openAppDetails(visibleApps.get(position));
                    return true;
                }
                return false;
            }
        });

        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s == null ? "" : s.toString().trim().toLowerCase(Locale.getDefault());
                applyFilter();
            }
        });

        settingsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSettings();
            }
        });

        defaultButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHomeSettings();
            }
        });

        loadState();
        palette = Palette.load(this, md3, monet);
        applyAppearance();
        refreshIconPack();
        reloadApps();
        registerSystemReceiver(packageReceiver, packageDataFilter());
    }

    private IntentFilter packageDataFilter() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
        filter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        filter.addDataScheme("package");
        return filter;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadState();
        palette = Palette.load(this, md3, monet);
        applyAppearance();
        if (refreshIconPack() || !appsLoaded) {
            reloadApps();
        }
        createFormats();
        updateClock();
        updateDefaultButton();

        if (!timeReceiverRegistered) {
            registerSystemReceiver(timeReceiver, new IntentFilter(Intent.ACTION_TIME_TICK));
            timeReceiverRegistered = true;
        }
        if (!wallpaperReceiverRegistered) {
            registerSystemReceiver(
                    wallpaperReceiver, new IntentFilter(Intent.ACTION_WALLPAPER_CHANGED));
            wallpaperReceiverRegistered = true;
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (timeReceiverRegistered) {
            unregisterReceiver(timeReceiver);
            timeReceiverRegistered = false;
        }
        if (wallpaperReceiverRegistered) {
            unregisterReceiver(wallpaperReceiver);
            wallpaperReceiverRegistered = false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(packageReceiver);
        } catch (IllegalArgumentException ignored) {
            // Already unregistered.
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (search != null) {
            search.setText("");
            search.clearFocus();
            root.requestFocus();
            hideKeyboard();
        }
    }

    @Override
    public void onBackPressed() {
        if (search != null && search.length() > 0) {
            search.setText("");
            search.clearFocus();
            root.requestFocus();
            hideKeyboard();
        }
        // A home screen should not disappear on Back.
    }

    private void loadState() {
        showWallpaper = prefs.getBoolean(
                Prefs.KEY_SHOW_WALLPAPER, true);
        wallpaperDim = Prefs.clamp(
                prefs.getInt(Prefs.KEY_WALLPAPER_DIM, Prefs.DEFAULT_WALLPAPER_DIM),
                0, Prefs.MAX_WALLPAPER_DIM);
        md3 = prefs.getBoolean(Prefs.KEY_MD3, false);
        monet = prefs.getBoolean(Prefs.KEY_MONET, false);
        iconSizeDp = Prefs.clamp(
                prefs.getInt(Prefs.KEY_ICON_SIZE, Prefs.DEFAULT_ICON_SIZE),
                Prefs.MIN_ICON_SIZE, Prefs.MAX_ICON_SIZE);
        columnsPref = prefs.getInt(Prefs.KEY_COLUMNS, Prefs.DEFAULT_COLUMNS);
        if (columnsPref != 0) {
            columnsPref = Prefs.clamp(
                    columnsPref, Prefs.MIN_COLUMNS, Prefs.MAX_COLUMNS);
        }
        iconPack = prefs.getString(Prefs.KEY_ICON_PACK, "");
        if (iconPack == null) {
            iconPack = "";
        }
    }

    private boolean refreshIconPack() {
        if (iconPackManager == null || !iconPack.equals(appliedIconPack)) {
            iconPackManager = IconPackManager.load(this, iconPack);
            appliedIconPack = iconPack;
            return true;
        }
        return false;
    }

    private void applyAppearance() {
        int columns = Prefs.effectiveColumns(this, columnsPref);
        grid.setNumColumns(columns);

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        int cellWidth = (screenWidth - dp(24)) / columns;
        int maxIconSize = cellWidth - dp(4);
        effectiveIconPx = Math.min(dp(iconSizeDp), maxIconSize);
        if (effectiveIconPx < dp(24)) {
            effectiveIconPx = dp(24);
        }
        adapter.iconSizePx = effectiveIconPx;
        adapter.labelColor = palette.labelColor;
        adapter.notifyDataSetChanged();

        root.setBackground(createRootBackground());
        getWindow().setNavigationBarColor(palette.background);
        searchContainer.setBackground(createSearchBackground());
        defaultButton.setBackground(createChipBackground());
        defaultButton.setTextColor(palette.chipText);
        settingsButton.setColorFilter(palette.gearIcon);
        settingsButton.setBackground(createGearBackground());

        clock.setTypeface(Typeface.create(
                palette.md3 ? "sans-serif" : "sans-serif-light", Typeface.NORMAL));
        clock.setTextColor(palette.onSurface);
        date.setTextColor(palette.onSurfaceVariant);
        search.setTextColor(palette.onSurface);
        search.setHintTextColor(palette.hintColor);
        search.setHighlightColor(Palette.alpha(palette.primary, 0.35f));
        search.setPaddingRelative(
                dp(palette.md3 ? 20 : 16), 0,
                dp(palette.md3 ? 54 : 52), 0);
        emptyView.setTextColor(palette.emptyColor);
        tintSearchIcon();

        int searchHeight = dp(palette.searchHeightDp);
        ViewGroup.LayoutParams searchParams = searchContainer.getLayoutParams();
        if (searchParams.height != searchHeight) {
            searchParams.height = searchHeight;
            searchContainer.setLayoutParams(searchParams);
        }
        int gearSize = dp(palette.md3 ? 44 : 40);
        int gearPadding = dp(palette.md3 ? 12 : 10);
        ViewGroup.LayoutParams gearParams = settingsButton.getLayoutParams();
        if (gearParams.width != gearSize || gearParams.height != gearSize) {
            gearParams.width = gearSize;
            gearParams.height = gearSize;
            settingsButton.setLayoutParams(gearParams);
        }
        settingsButton.setPadding(gearPadding, gearPadding, gearPadding, gearPadding);
    }

    private void tintSearchIcon() {
        Drawable[] drawables = search.getCompoundDrawablesRelative();
        if (drawables != null && drawables.length > 0 && drawables[0] != null) {
            Drawable icon = drawables[0].mutate();
            icon.setColorFilter(palette.searchIcon, PorterDuff.Mode.SRC_IN);
            search.setCompoundDrawablesRelativeWithIntrinsicBounds(
                    icon, drawables[1], drawables[2], drawables[3]);
        }
    }

    private Drawable createRootBackground() {
        int color;
        if (showWallpaper) {
            color = Palette.alpha(palette.scrimColor, wallpaperDim / 100f);
        } else {
            color = palette.background;
        }
        return new ColorDrawable(color);
    }

    private Drawable createSearchBackground() {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setColor(palette.searchBg);
        background.setCornerRadius(dp(palette.searchCornerDp));
        if (palette.searchStroke != 0) {
            background.setStroke(dp(1), palette.searchStroke);
        }
        return background;
    }

    private Drawable createChipBackground() {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setColor(palette.chipBg);
        shape.setCornerRadius(dp(palette.chipCornerDp));
        return new RippleDrawable(
                ColorStateList.valueOf(Palette.alpha(palette.chipText, 0.25f)),
                shape, null);
    }

    private Drawable createGearBackground() {
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(palette.gearBg);
        return new RippleDrawable(
                ColorStateList.valueOf(Palette.alpha(palette.onSurface, 0.20f)),
                shape, null);
    }

    private void createFormats() {
        String timePattern = android.text.format.DateFormat.is24HourFormat(this)
                ? "HH:mm" : "h:mm";
        timeFormat = new SimpleDateFormat(timePattern, Locale.getDefault());
        dateFormat = DateFormat.getDateInstance(DateFormat.FULL, Locale.getDefault());
    }

    private void updateClock() {
        if (timeFormat == null || dateFormat == null) {
            createFormats();
        }
        Date now = new Date();
        clock.setText(timeFormat.format(now));
        date.setText(dateFormat.format(now));
    }

    private void reloadApps() {
        refreshIconPack();
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolveInfos =
                packageManager.queryIntentActivities(launcherIntent, 0);

        Map<String, AppEntry> byPackage = new LinkedHashMap<>();
        for (ResolveInfo info : resolveInfos) {
            if (info.activityInfo == null) {
                continue;
            }
            String packageName = info.activityInfo.packageName;
            if (getPackageName().equals(packageName) || byPackage.containsKey(packageName)) {
                continue;
            }

            CharSequence labelValue = info.loadLabel(packageManager);
            String label = labelValue == null ? packageName : labelValue.toString();
            AppEntry entry = new AppEntry();
            entry.packageName = packageName;
            entry.component = new ComponentName(packageName, info.activityInfo.name);
            entry.label = label;
            entry.searchLabel = label.toLowerCase(Locale.getDefault());
            Drawable original = info.loadIcon(packageManager);
            entry.icon = iconPackManager == null
                    ? original : iconPackManager.getIcon(packageName, original);
            byPackage.put(packageName, entry);
        }

        allApps.clear();
        allApps.addAll(byPackage.values());
        Collections.sort(allApps, new Comparator<AppEntry>() {
            @Override
            public int compare(AppEntry left, AppEntry right) {
                int result = collator.compare(left.label, right.label);
                if (result != 0) {
                    return result;
                }
                return left.packageName.compareTo(right.packageName);
            }
        });
        appsLoaded = true;
        applyFilter();
    }

    private void applyFilter() {
        visibleApps.clear();
        for (AppEntry entry : allApps) {
            if (query.isEmpty() || entry.searchLabel.contains(query)) {
                visibleApps.add(entry);
            }
        }
        adapter.notifyDataSetChanged();
        if (visibleApps.isEmpty()) {
            emptyView.setText(allApps.isEmpty()
                    ? R.string.empty_apps
                    : R.string.empty_search);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            emptyView.setVisibility(View.GONE);
            grid.setSelection(0);
        }
    }

    private void updateDefaultButton() {
        defaultButton.setVisibility(isDefaultHome() ? View.GONE : View.VISIBLE);
    }

    private boolean isDefaultHome() {
        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
        homeIntent.addCategory(Intent.CATEGORY_HOME);
        ResolveInfo info = packageManager.resolveActivity(
                homeIntent, PackageManager.MATCH_DEFAULT_ONLY);
        return info != null
                && info.activityInfo != null
                && getPackageName().equals(info.activityInfo.packageName);
    }

    private void openHomeSettings() {
        Intent intent = new Intent(Settings.ACTION_HOME_SETTINGS);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException first) {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (ActivityNotFoundException | SecurityException second) {
                Toast.makeText(this, R.string.settings_failed, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openSettings() {
        hideKeyboard();
        search.clearFocus();
        root.requestFocus();
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private void openApp(AppEntry entry) {
        hideKeyboard();
        if (search.length() > 0) {
            search.setText("");
        }
        search.clearFocus();
        root.requestFocus();

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.setComponent(entry.component);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        try {
            startActivity(intent);
            overridePendingTransition(0, 0);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.launch_failed, Toast.LENGTH_SHORT).show();
            reloadApps();
        } catch (SecurityException e) {
            Toast.makeText(this, R.string.launch_failed, Toast.LENGTH_SHORT).show();
            reloadApps();
        }
    }

    private void openAppDetails(AppEntry entry) {
        hideKeyboard();
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + entry.packageName));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, R.string.details_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void hideKeyboard() {
        InputMethodManager inputMethodManager =
                (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (inputMethodManager != null && search != null && search.getWindowToken() != null) {
            inputMethodManager.hideSoftInputFromWindow(search.getWindowToken(), 0);
        }
    }

    private void registerSystemReceiver(BroadcastReceiver receiver, IntentFilter filter) {
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(receiver, filter);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private final class AppAdapter extends BaseAdapter {
        int iconSizePx;
        int labelColor;

        @Override
        public int getCount() {
            return visibleApps.size();
        }

        @Override
        public Object getItem(int position) {
            return visibleApps.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.item_app, parent, false);
                holder = new ViewHolder();
                holder.icon = (ImageView) convertView.findViewById(R.id.app_icon);
                holder.label = (TextView) convertView.findViewById(R.id.app_label);
                convertView.setTag(holder);
            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            AppEntry entry = visibleApps.get(position);
            if (iconSizePx > 0) {
                ViewGroup.LayoutParams params = holder.icon.getLayoutParams();
                if (params.width != iconSizePx || params.height != iconSizePx) {
                    params.width = iconSizePx;
                    params.height = iconSizePx;
                    holder.icon.setLayoutParams(params);
                }
            }
            holder.icon.setImageDrawable(entry.icon);
            holder.label.setText(entry.label);
            holder.label.setTextColor(labelColor);
            return convertView;
        }
    }

    private static final class ViewHolder {
        ImageView icon;
        TextView label;
    }

    private static final class AppEntry {
        String packageName;
        ComponentName component;
        String label;
        String searchLabel;
        Drawable icon;
    }
}
