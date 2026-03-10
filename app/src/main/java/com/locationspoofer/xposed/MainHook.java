package com.locationspoofer.xposed;

import android.location.Location;

import java.util.TimeZone;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {

    private static final String TAG = "[LocationSpoofer]";

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {

        XposedBridge.log(TAG + " Hooking package: " + lpparam.packageName);

        // ── 1. Location.getLatitude() ─────────────────────────────
        XposedHelpers.findAndHookMethod(
                Location.class, "getLatitude",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        param.setResult(FakeLocationHelper.getFakeLatitude());
                    }
                }
        );

        // ── 2. Location.getLongitude() ────────────────────────────
        XposedHelpers.findAndHookMethod(
                Location.class, "getLongitude",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        param.setResult(FakeLocationHelper.getFakeLongitude());
                    }
                }
        );

        // ── 3. Location.isFromMockProvider() ──────────────────────
        XposedHelpers.findAndHookMethod(
                Location.class, "isFromMockProvider",
                XC_MethodReplacement.returnConstant(false)
        );

        // ── 4. Location.isMock() ──────────────────────────────────
        XposedHelpers.findAndHookMethod(
                Location.class, "isMock",
                XC_MethodReplacement.returnConstant(false)
        );

        // ── 5. TimeZone.getDefault() ──────────────────────────────
        // Skip system_server to avoid breaking alarms/scheduling
        if (!lpparam.packageName.equals("android")) {
            XposedHelpers.findAndHookMethod(
                    TimeZone.class, "getDefault",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            String tz = LocationConfig.getTimezone();
                            param.setResult(TimeZone.getTimeZone(tz));
                        }
                    }
            );
        }

        // ── 6. TelephonyManager.getNetworkCountryIso() ───────────
        try {
            XposedHelpers.findAndHookMethod(
                    "android.telephony.TelephonyManager",
                    lpparam.classLoader,
                    "getNetworkCountryIso",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            param.setResult(LocationConfig.getCountry());
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + " Failed to hook getNetworkCountryIso: " + t.getMessage());
        }

        // ── 7. TelephonyManager.getSimCountryIso() ───────────────
        try {
            XposedHelpers.findAndHookMethod(
                    "android.telephony.TelephonyManager",
                    lpparam.classLoader,
                    "getSimCountryIso",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            param.setResult(LocationConfig.getCountry());
                        }
                    }
            );
        } catch (Throwable t) {
            XposedBridge.log(TAG + " Failed to hook getSimCountryIso: " + t.getMessage());
        }

        XposedBridge.log(TAG + " All hooks installed for: " + lpparam.packageName);
    }
}
