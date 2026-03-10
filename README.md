# Location Spoofer

LSPosed/Xposed module that spoofs GPS coordinates, timezone, and network country on rooted Android devices. Configuration is read from a single system property — no config files, no network access, no permissions needed.

## How it works

The module hooks the `Location` class directly rather than `LocationManager`. Since every location source (GPS, Network, Fused, Play Services) ultimately delivers a `Location` object, hooking `getLatitude()` and `getLongitude()` at the class level intercepts **all** location reads — one hook point instead of dozens.

### Hooked APIs

| # | Method | Effect |
|---|--------|--------|
| 1 | `Location.getLatitude()` | Returns fake latitude with ±11m jitter |
| 2 | `Location.getLongitude()` | Returns fake longitude with ±11m jitter |
| 3 | `Location.isFromMockProvider()` | Always returns `false` |
| 4 | `Location.isMock()` | Always returns `false` |
| 5 | `TimeZone.getDefault()` | Returns matching timezone (skipped in `system_server`) |
| 6 | `TelephonyManager.getNetworkCountryIso()` | Returns matching country code |
| 7 | `TelephonyManager.getSimCountryIso()` | Returns matching country code |

### Jitter

Each call to `getLatitude()` / `getLongitude()` adds random jitter of ±0.0001° (~11 meters) to avoid exact-coordinate detection patterns.

### TimeZone hook skip

The `TimeZone.getDefault()` hook is intentionally **skipped** in `system_server` (package `"android"`) to avoid breaking system alarms and job scheduling. It only activates in app processes.

## Requirements

- Android 12+ (API 31)
- Root (KernelSU, Magisk, etc.)
- Zygisk
- LSPosed (loaded via Zygisk)

## Configuration

The module reads from a single system property:

```
persist.locspoof = "COUNTRY,LAT,LON,TIMEZONE"
```

Set it via ADB (requires root):

```bash
adb shell su -c "setprop persist.locspoof 'US,40.7128,-74.006,America/New_York'"
```

The property is re-read on every hooked call, so changes take effect immediately — no reboot needed. The `persist.*` prefix ensures the value survives reboots.

### Why a system property?

File-based config (e.g. `/data/local/tmp/`) doesn't work because `system_server` runs in a restricted SELinux domain and can't read `shell_data_file` context. System properties are readable by all processes regardless of SELinux domain.

### Supported locations

| Country | City | Coordinates | Timezone |
|---------|------|-------------|----------|
| CZ | Prague | 50.0755, 14.4378 | Europe/Prague |
| US | New York | 40.7128, -74.006 | America/New_York |
| DE | Berlin | 52.52, 13.405 | Europe/Berlin |
| GB | London | 51.5074, -0.1278 | Europe/London |
| FR | Paris | 48.8566, 2.3522 | Europe/Paris |
| NL | Amsterdam | 52.3676, 4.9041 | Europe/Amsterdam |
| JP | Tokyo | 35.6762, 139.6503 | Asia/Tokyo |
| SG | Singapore | 1.3521, 103.8198 | Asia/Singapore |
| BR | São Paulo | -23.5505, -46.6333 | America/Sao_Paulo |
| AU | Sydney | -33.8688, 151.2093 | Australia/Sydney |
| PL | Warsaw | 52.2297, 21.0122 | Europe/Warsaw |
| SK | Bratislava | 48.1486, 17.1077 | Europe/Bratislava |

You can use any coordinates — the table above is just what the companion sync script supports out of the box.

## Build

```bash
ANDROID_HOME=/path/to/Android/Sdk ./gradlew assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Installation

1. Install the APK: `adb install app-debug.apk`
2. Open **LSPosed Manager** → **Modules** → **Location Spoofer** → toggle **ON**
3. Add target apps to the module scope (each app must be added individually)
4. Reboot the device
5. Set the location property (see Configuration above)
6. Force-stop and relaunch target apps — hooks activate at process start

### Module scope

LSPosed injects hooks at zygote fork time, per-process. Adding "System Framework" alone is **not enough** — you must add each target app individually in the LSPosed scope.

## Source structure

```
app/src/main/java/com/locationspoofer/xposed/
├── MainHook.java          — IXposedHookLoadPackage entry point, installs all hooks
├── LocationConfig.java    — reads persist.locspoof, parses country/lat/lon/timezone
└── FakeLocationHelper.java — applies ±11m jitter, builds fake Location objects
```
