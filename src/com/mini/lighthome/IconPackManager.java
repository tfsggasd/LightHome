package com.mini.lighthome;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;

import java.io.InputStream;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class IconPackManager {
    private static final String[] PACK_CATEGORIES = {
            "org.adw.launcher.THEMES",
            "org.adw.launcher.THEME",
            "com.anddoes.launcher.THEME",
            "com.anddoes.launcher.THEMES",
            "com.teslacoilsw.launcher.THEME",
            "com.teslacoilsw.launcher.THEMES",
            "com.nova.launcher.THEMES",
            "com.gau.go.launcherex.theme",
            "com.gau.go.launcherex.themes",
            "org.zeam.intent.THEME",
            "com.tencent.qqlauncher.theme",
            "com.qihoo360.launcher.theme",
            "com.htc.launcher.theme",
            "com.lge.launcher2.theme",
            "com.sec.android.app.launcher.theme"
    };

    static final class Pack {
        final String packageName;
        final String label;

        Pack(String packageName, String label) {
            this.packageName = packageName;
            this.label = label;
        }
    }

    private final String selectedPackage;
    private final Resources packResources;
    private final Map<String, String> iconNames = new LinkedHashMap<>();
    private final Map<String, Integer> resourceIds = new LinkedHashMap<>();

    private IconPackManager(String selectedPackage, Resources packResources) {
        this.selectedPackage = selectedPackage;
        this.packResources = packResources;
    }

    static IconPackManager load(Context context, String packageName) {
        Resources resources = null;
        Context packContext = null;
        if (packageName != null && !packageName.isEmpty()) {
            try {
                packContext = context.createPackageContext(
                        packageName, Context.CONTEXT_IGNORE_SECURITY);
                resources = packContext.getResources();
            } catch (Throwable ignored) {
                packContext = null;
                resources = null;
            }
        }

        IconPackManager manager = new IconPackManager(packageName, resources);
        if (packContext != null && resources != null) {
            manager.readAsset(packContext, "appfilter.xml");
            manager.readAsset(packContext, "iconpack.xml");
            manager.readAsset(packContext, "appfilter");
            manager.readAsset(packContext, "iconpack");
            manager.readResourceXml(resources, packageName);
        }
        return manager;
    }

    Drawable getIcon(String packageName, Drawable fallback) {
        if (packResources == null || packageName == null) {
            return fallback;
        }
        String iconName = iconNames.get(packageName);
        if (iconName == null || iconName.isEmpty()) {
            return fallback;
        }
        String resourceName = cleanResourceName(iconName);
        if (resourceName.isEmpty()) {
            return fallback;
        }

        Integer resourceId = resourceIds.get(resourceName);
        if (resourceId == null) {
            int found = 0;
            if (selectedPackage != null) {
                found = packResources.getIdentifier(
                        resourceName, "drawable", selectedPackage);
                if (found == 0) {
                    found = packResources.getIdentifier(
                            resourceName, "mipmap", selectedPackage);
                }
            }
            resourceId = found;
            resourceIds.put(resourceName, resourceId);
        }
        if (resourceId == 0) {
            return fallback;
        }
        try {
            Drawable drawable = packResources.getDrawable(resourceId);
            return drawable != null ? drawable : fallback;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private void readAsset(Context packContext, String fileName) {
        InputStream inputStream = null;
        try {
            inputStream = packContext.getAssets().open(fileName);
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(inputStream, null);
            parseXml(parser);
        } catch (Throwable ignored) {
            // Many packs only ship one of these files, or use a layout we do not understand.
        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private void readResourceXml(Resources resources, String packageName) {
        try {
            int xmlId = resources.getIdentifier("appfilter", "xml", packageName);
            if (xmlId != 0) {
                parseXml(resources.getXml(xmlId));
            }
        } catch (Throwable ignored) {
        }
    }

    private void parseXml(XmlPullParser parser) {
        try {
            int event = parser.getEventType();
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG
                        && "item".equals(parser.getName())) {
                    String component = parser.getAttributeValue(null, "component");
                    String drawable = parser.getAttributeValue(null, "drawable");
                    if (component != null && drawable != null) {
                        String packageName = packageFromComponent(component);
                        if (!packageName.isEmpty()) {
                            iconNames.put(packageName, drawable.trim());
                        }
                    }
                }
                event = parser.next();
            }
        } catch (Throwable ignored) {
        }
    }

    private static String packageFromComponent(String component) {
        String value = component.trim();
        int brace = value.indexOf('{');
        int end = value.lastIndexOf('}');
        if (brace >= 0 && end > brace) {
            value = value.substring(brace + 1, end);
        }
        int slash = value.indexOf('/');
        if (slash > 0) {
            value = value.substring(0, slash);
        }
        return value.trim();
    }

    private static String cleanResourceName(String name) {
        String value = name.trim();
        int slash = value.lastIndexOf('/');
        if (slash >= 0) {
            value = value.substring(slash + 1);
        }
        if (value.startsWith("@")) {
            value = value.substring(1);
        }
        return value;
    }

    static List<Pack> findPacks(Context context) {
        PackageManager packageManager = context.getPackageManager();
        Map<String, Pack> found = new LinkedHashMap<>();

        for (String category : PACK_CATEGORIES) {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(category);
            List<ResolveInfo> resolveInfos;
            try {
                resolveInfos = packageManager.queryIntentActivities(intent, 0);
            } catch (Throwable ignored) {
                continue;
            }
            for (ResolveInfo info : resolveInfos) {
                if (info.activityInfo == null) {
                    continue;
                }
                String packageName = info.activityInfo.packageName;
                if (getSelfPackage(context).equals(packageName)
                        || found.containsKey(packageName)) {
                    continue;
                }
                CharSequence labelValue = info.loadLabel(packageManager);
                String label = labelValue == null
                        ? packageName : labelValue.toString();
                found.put(packageName, new Pack(packageName, label));
            }
        }

        List<Pack> packs = new ArrayList<>(found.values());
        final Collator collator = Collator.getInstance(Locale.getDefault());
        Collections.sort(packs, new Comparator<Pack>() {
            @Override
            public int compare(Pack left, Pack right) {
                int result = collator.compare(left.label, right.label);
                return result != 0
                        ? result : left.packageName.compareTo(right.packageName);
            }
        });
        return packs;
    }

    private static String getSelfPackage(Context context) {
        return context.getPackageName();
    }
}
