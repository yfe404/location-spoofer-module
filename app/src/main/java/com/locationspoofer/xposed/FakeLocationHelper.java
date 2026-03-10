package com.locationspoofer.xposed;

import android.location.Location;
import android.os.SystemClock;

import java.util.Random;

public class FakeLocationHelper {

    private static final Random RNG = new Random();

    /** Add +-0.0001 degrees (~11m) jitter to avoid exact-coordinate detection */
    private static double jitter(double coord) {
        return coord + (RNG.nextDouble() - 0.5) * 0.0002;
    }

    public static double getFakeLatitude() {
        return jitter(LocationConfig.getLatitude());
    }

    public static double getFakeLongitude() {
        return jitter(LocationConfig.getLongitude());
    }

    public static Location buildFakeLocation(String provider) {
        Location loc = new Location(provider != null ? provider : "gps");
        loc.setLatitude(getFakeLatitude());
        loc.setLongitude(getFakeLongitude());
        loc.setAccuracy(5.0f + RNG.nextFloat() * 10.0f);
        loc.setAltitude(100.0 + RNG.nextDouble() * 50.0);
        loc.setTime(System.currentTimeMillis());
        loc.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
        return loc;
    }
}
