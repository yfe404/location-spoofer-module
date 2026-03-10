package com.locationspoofer.xposed;

import android.annotation.SuppressLint;

import de.robv.android.xposed.XposedBridge;

public class LocationConfig {

    private static final String PROP_NAME = "persist.locspoof";

    // Defaults: Prague, CZ
    private static String country = "cz";
    private static double latitude = 50.0755;
    private static double longitude = 14.4378;
    private static String timezone = "Europe/Prague";

    private static String lastPropValue = "";
    private static boolean loaded = false;

    @SuppressLint("PrivateApi")
    private static String getSystemProperty(String key) {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            return (String) sp.getMethod("get", String.class, String.class)
                    .invoke(null, key, "");
        } catch (Exception e) {
            return "";
        }
    }

    public static synchronized void ensureLoaded() {
        try {
            String prop = getSystemProperty(PROP_NAME);
            if (prop.isEmpty()) {
                if (!loaded) {
                    XposedBridge.log("[LocationSpoofer] Property not set, using defaults (Prague/CZ)");
                    loaded = true;
                }
                return;
            }

            if (prop.equals(lastPropValue)) {
                return; // unchanged
            }
            lastPropValue = prop;

            // Format: "US,40.7128,-74.0060,America/New_York"
            String[] parts = prop.split(",", 4);
            if (parts.length < 4) {
                XposedBridge.log("[LocationSpoofer] Malformed property: " + prop);
                return;
            }

            country = parts[0].trim().toLowerCase();
            latitude = Double.parseDouble(parts[1].trim());
            longitude = Double.parseDouble(parts[2].trim());
            timezone = parts[3].trim();
            loaded = true;

            XposedBridge.log("[LocationSpoofer] Config loaded: " + country + " " + latitude + "," + longitude + " " + timezone);
        } catch (Exception e) {
            XposedBridge.log("[LocationSpoofer] Config read error: " + e.getMessage());
        }
    }

    public static String getCountry() { ensureLoaded(); return country; }
    public static double getLatitude() { ensureLoaded(); return latitude; }
    public static double getLongitude() { ensureLoaded(); return longitude; }
    public static String getTimezone() { ensureLoaded(); return timezone; }
}
