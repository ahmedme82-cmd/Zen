# DeepZen Calls (for realme 11 / Android 15)

A strict focus lockdown app with **both incoming and outgoing phone calls** enabled, buildable directly on GitHub without a PC.

## Step 1: Build the APK on GitHub (No PC Needed)
1. Unzip `DeepZenCalls.zip` on your phone.
2. Create a new repository on GitHub (e.g. `DeepZenCalls`) in your phone's browser.
3. Upload the files (including the `.github` folder!) to the repository.
4. Go to the **Actions** tab on GitHub -> wait ~2 minutes for **Build DeepZenCalls APK** to turn green.
5. Open the completed run and download **DeepZenCalls-APK** at the bottom, unzip it, and install `app-debug.apk`.

## Step 2: One-Time Device Owner Activation (On Phone via Termux)
1. Go to **Settings > Users & accounts** and temporarily remove your Google account (and realme account if signed in).
2. Enable **Developer options** (Settings > About device > Version > tap Version number 7 times), then turn on **Wireless debugging** (and **Disable permission monitoring** at the bottom if shown).
3. Install **Termux** (from F-Droid or GitHub), open it, and run:
   ```bash
   pkg update && pkg install android-tools -y
   ```
4. Tap **Wireless debugging > Pair device with pairing code** (keep it in split screen or floating window) and run in Termux:
   ```bash
   adb pair localhost:<PAIRING_PORT>
   ```
   Enter the 6-digit pairing code.
5. Check the main IP & Port on the Wireless debugging screen and run:
   ```bash
   adb connect localhost:<PORT>
   adb shell dpm set-device-owner com.deepzen.calls/.ZenDeviceAdminReceiver
   ```
6. Once it prints `Success: Device owner set to package...`, sign back into your Google account.
