package com.mini.lighthome;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.util.List;

public class SettingsActivity extends Activity {

    private SharedPreferences prefs;
    private Palette palette;

    private int iconSizeDp;
    private int columnsPref;
    private int wallpaperDim;
    private boolean showWallpaper;
    private boolean md3;
    private boolean monet;
    private String iconPack;
    private String iconPackLabel;

    private View root;
    private ImageButton backButton;
    private TextView title;
    private TextView iconSizeValue;
    private TextView columnsValue;
    private TextView wallpaperDimValue;
    private TextView packValue;
    private SeekBar iconSizeSeek;
    private SeekBar columnsSeek;
    private SeekBar wallpaperDimSeek;
    private Switch wallpaperSwitch;
    private Switch md3Switch;
    private Switch monetSwitch;
    private LinearLayout wallpaperDimRow;
    private LinearLayout packRow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = Prefs.get(this);
        loadValues();
        palette = Palette.load(this, md3, monet);

        getWindow().setBackgroundDrawable(new ColorDrawable(palette.background));
        getWindow().setStatusBarColor(palette.background);
        getWindow().setNavigationBarColor(palette.background);

        setContentView(R.layout.activity_settings);

        root = findViewById(R.id.settings_root);
        backButton = (ImageButton) findViewById(R.id.settings_back);
        title = (TextView) findViewById(R.id.settings_title);
        iconSizeValue = (TextView) findViewById(R.id.icon_size_value);
        columnsValue = (TextView) findViewById(R.id.columns_value);
        wallpaperDimValue = (TextView) findViewById(R.id.wallpaper_dim_value);
        packValue = (TextView) findViewById(R.id.pack_value);
        iconSizeSeek = (SeekBar) findViewById(R.id.icon_size_seek);
        columnsSeek = (SeekBar) findViewById(R.id.columns_seek);
        wallpaperDimSeek = (SeekBar) findViewById(R.id.wallpaper_dim_seek);
        wallpaperSwitch = (Switch) findViewById(R.id.wallpaper_switch);
        md3Switch = (Switch) findViewById(R.id.md3_switch);
        monetSwitch = (Switch) findViewById(R.id.monet_switch);
        wallpaperDimRow = (LinearLayout) findViewById(R.id.wallpaper_dim_row);
        packRow = (LinearLayout) findViewById(R.id.pack_row);

        bindValues();
        setupListeners();
        applyColors();
        updateWallpaperControls();
        updatePackValue();
    }

    private void loadValues() {
        iconSizeDp = Prefs.clamp(
                prefs.getInt(Prefs.KEY_ICON_SIZE, Prefs.DEFAULT_ICON_SIZE),
                Prefs.MIN_ICON_SIZE, Prefs.MAX_ICON_SIZE);
        columnsPref = prefs.getInt(Prefs.KEY_COLUMNS, Prefs.DEFAULT_COLUMNS);
        if (columnsPref != 0) {
            columnsPref = Prefs.clamp(
                    columnsPref, Prefs.MIN_COLUMNS, Prefs.MAX_COLUMNS);
        }
        showWallpaper = prefs.getBoolean(Prefs.KEY_SHOW_WALLPAPER, true);
        wallpaperDim = Prefs.clamp(
                prefs.getInt(Prefs.KEY_WALLPAPER_DIM, Prefs.DEFAULT_WALLPAPER_DIM),
                0, Prefs.MAX_WALLPAPER_DIM);
        md3 = prefs.getBoolean(Prefs.KEY_MD3, false);
        monet = prefs.getBoolean(Prefs.KEY_MONET, false);
        iconPack = prefs.getString(Prefs.KEY_ICON_PACK, "");
        if (iconPack == null) {
            iconPack = "";
        }
        iconPackLabel = prefs.getString(
                Prefs.KEY_ICON_PACK_LABEL, getString(R.string.system_icons));
        if (iconPackLabel == null || iconPackLabel.isEmpty()) {
            iconPackLabel = getString(R.string.system_icons);
        }
    }

    private void bindValues() {
        iconSizeSeek.setMax(Prefs.MAX_ICON_SIZE - Prefs.MIN_ICON_SIZE);
        iconSizeSeek.setProgress(iconSizeDp - Prefs.MIN_ICON_SIZE);
        columnsSeek.setMax(Prefs.MAX_COLUMNS - Prefs.MIN_COLUMNS + 1);
        columnsSeek.setProgress(columnsPref == 0 ? 0 : columnsPref - 3);
        wallpaperDimSeek.setMax(Prefs.MAX_WALLPAPER_DIM);
        wallpaperDimSeek.setProgress(wallpaperDim);

        wallpaperSwitch.setChecked(showWallpaper);
        md3Switch.setChecked(md3);
        monetSwitch.setChecked(monet);

        iconSizeValue.setText(getString(R.string.icon_size_value, iconSizeDp));
        updateColumnsValue();
        wallpaperDimValue.setText(getString(R.string.percent_value, wallpaperDim));
    }

    private void setupListeners() {
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        iconSizeSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) {
                    return;
                }
                iconSizeDp = Prefs.MIN_ICON_SIZE + progress;
                iconSizeValue.setText(getString(R.string.icon_size_value, iconSizeDp));
                prefs.edit().putInt(Prefs.KEY_ICON_SIZE, iconSizeDp).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        columnsSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) {
                    return;
                }
                columnsPref = progress == 0 ? 0 : progress + 3;
                updateColumnsValue();
                prefs.edit().putInt(Prefs.KEY_COLUMNS, columnsPref).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        wallpaperDimSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) {
                    return;
                }
                wallpaperDim = progress;
                wallpaperDimValue.setText(getString(R.string.percent_value, wallpaperDim));
                prefs.edit().putInt(Prefs.KEY_WALLPAPER_DIM, wallpaperDim).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        wallpaperSwitch.setOnCheckedChangeListener(
                new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(android.widget.CompoundButton buttonView,
                                                 boolean isChecked) {
                        showWallpaper = isChecked;
                        prefs.edit()
                                .putBoolean(Prefs.KEY_SHOW_WALLPAPER, showWallpaper)
                                .apply();
                        updateWallpaperControls();
                    }
                });

        md3Switch.setOnCheckedChangeListener(
                new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(android.widget.CompoundButton buttonView,
                                                 boolean isChecked) {
                        prefs.edit()
                                .putBoolean(Prefs.KEY_MD3, isChecked)
                                .apply();
                        recreate();
                    }
                });

        monetSwitch.setOnCheckedChangeListener(
                new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(android.widget.CompoundButton buttonView,
                                                 boolean isChecked) {
                        prefs.edit()
                                .putBoolean(Prefs.KEY_MONET, isChecked)
                                .apply();
                        recreate();
                    }
                });

        packRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showIconPackDialog();
            }
        });
    }

    private void updateColumnsValue() {
        if (columnsPref == 0) {
            columnsValue.setText(getString(
                    R.string.auto_columns, Prefs.autoColumns(this)));
        } else {
            columnsValue.setText(getString(R.string.columns_value, columnsPref));
        }
    }

    private void updatePackValue() {
        packValue.setText(iconPackLabel);
    }

    private void updateWallpaperControls() {
        wallpaperDimSeek.setEnabled(showWallpaper);
        wallpaperDimRow.setAlpha(showWallpaper ? 1f : 0.4f);
    }

    private void applyColors() {
        root.setBackgroundColor(palette.background);
        getWindow().setStatusBarColor(palette.background);
        getWindow().setNavigationBarColor(palette.background);

        title.setTextColor(palette.onSurface);
        backButton.setColorFilter(palette.onSurface);

        int[] primaryTexts = {
                R.id.icon_size_label,
                R.id.columns_label,
                R.id.wallpaper_label,
                R.id.wallpaper_dim_label,
                R.id.md3_label,
                R.id.monet_label,
                R.id.pack_label
        };
        for (int id : primaryTexts) {
            ((TextView) findViewById(id)).setTextColor(palette.onSurface);
        }

        int[] secondaryTexts = {
                R.id.icon_size_value,
                R.id.columns_value,
                R.id.wallpaper_dim_value,
                R.id.md3_desc,
                R.id.monet_desc,
                R.id.pack_value,
                R.id.pack_chevron,
                R.id.settings_footer
        };
        for (int id : secondaryTexts) {
            ((TextView) findViewById(id)).setTextColor(palette.onSurfaceVariant);
        }

        int[] sections = {
                R.id.section_layout,
                R.id.section_appearance,
                R.id.section_icons
        };
        for (int id : sections) {
            ((TextView) findViewById(id)).setTextColor(palette.sectionColor);
        }

        int[] cards = {
                R.id.card_layout,
                R.id.card_appearance,
                R.id.card_icons
        };
        for (int id : cards) {
            View card = findViewById(id);
            card.setBackground(rounded(palette.cardBackground, palette.cardCornerDp));
        }

        tintSeekBar(iconSizeSeek);
        tintSeekBar(columnsSeek);
        tintSeekBar(wallpaperDimSeek);
        tintSwitch(wallpaperSwitch);
        tintSwitch(md3Switch);
        tintSwitch(monetSwitch);

        GradientDrawable rippleShape = new GradientDrawable();
        rippleShape.setColor(Color.TRANSPARENT);
        rippleShape.setCornerRadius(dp(16));
        packRow.setBackground(new RippleDrawable(
                ColorStateList.valueOf(Palette.alpha(palette.onSurface, 0.12f)),
                rippleShape, null));
    }

    private void tintSeekBar(SeekBar seekBar) {
        ColorStateList tint = ColorStateList.valueOf(palette.controlTint);
        seekBar.setProgressTintList(tint);
        seekBar.setThumbTintList(tint);
        seekBar.setProgressBackgroundTintList(
                ColorStateList.valueOf(Palette.alpha(palette.onSurfaceVariant, 0.28f)));
    }

    private void tintSwitch(Switch switchView) {
        if (Build.VERSION.SDK_INT >= 23) {
            int[][] states = {
                    {-android.R.attr.state_checked},
                    {android.R.attr.state_checked}
            };
            switchView.setThumbTintList(new ColorStateList(
                    states,
                    new int[]{palette.onSurfaceVariant, palette.onPrimary}));
            switchView.setTrackTintList(new ColorStateList(
                    states,
                    new int[]{palette.surfaceContainerHigh, palette.primary}));
        }
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setColor(color);
        background.setCornerRadius(dp(radiusDp));
        return background;
    }

    private void showIconPackDialog() {
        final List<IconPackManager.Pack> packs = IconPackManager.findPacks(this);
        if (packs.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.choose_icon_pack)
                    .setMessage(R.string.no_icon_packs)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }

        CharSequence[] items = new CharSequence[packs.size() + 1];
        items[0] = getString(R.string.system_icons);
        int checked = 0;
        for (int i = 0; i < packs.size(); i++) {
            IconPackManager.Pack pack = packs.get(i);
            items[i + 1] = pack.label;
            if (pack.packageName.equals(iconPack)) {
                checked = i + 1;
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.choose_icon_pack)
                .setSingleChoiceItems(items, checked, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            selectIconPack("", getString(R.string.system_icons));
                        } else {
                            IconPackManager.Pack pack = packs.get(which - 1);
                            selectIconPack(pack.packageName, pack.label);
                        }
                        dialog.dismiss();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void selectIconPack(String packageName, String label) {
        iconPack = packageName;
        iconPackLabel = label;
        prefs.edit()
                .putString(Prefs.KEY_ICON_PACK, iconPack)
                .putString(Prefs.KEY_ICON_PACK_LABEL, iconPackLabel)
                .apply();
        updatePackValue();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
