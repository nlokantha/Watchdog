package com.nlokantha.watchdog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;

public class WatchdogUtils {
    @SuppressLint("SdCardPath")
    private static final String HEARTBEAT_FILE =
            "/sdcard/C3DSS/app_heartbeat.txt";

    private static final long MAX_DELAY = 3 * 60 * 1000; // 3 minutes

    public static void checkMainAppOrReboot(Context context) {
        try {
            File file = new File(HEARTBEAT_FILE);

            if (!file.exists()) {
                reboot();
                return;
            }

            BufferedReader br = new BufferedReader(new FileReader(file));
            long last = Long.parseLong(br.readLine());
            br.close();

            long now = System.currentTimeMillis();

            if (now - last > MAX_DELAY) {
                reboot();
            }

        } catch (Exception e) {
            reboot();
        }
    }

    private static void reboot() {
        try {
            Log.d("Watchdog", "try to reboot");
            Process p = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(p.getOutputStream());
            os.writeBytes("reboot\n");
            os.flush();
            os.close();
        } catch (Exception ignored) {
        }
    }
}
