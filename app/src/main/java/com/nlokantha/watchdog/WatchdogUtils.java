package com.nlokantha.watchdog;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Environment;
import android.util.Log;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;

public class WatchdogUtils {
    @SuppressLint("SdCardPath")
    private static final String HEARTBEAT_FILE = new File(Environment.getExternalStorageDirectory(),
            "C3DSS/app_heartbeat.txt").getAbsolutePath();

    private static final long MAX_DELAY = 3 * 60 * 1000; // 3 minutes

    public static void checkMainAppOrReboot(Context context) {
        try {
            File file = new File(HEARTBEAT_FILE);

            if (!file.exists()) {
                reboot(context);
                return;
            }

            BufferedReader br = new BufferedReader(new FileReader(file));
            long last = Long.parseLong(br.readLine());
            br.close();

            long now = System.currentTimeMillis();

            if (now - last > MAX_DELAY) {
                reboot(context);
            }

        } catch (Exception e) {
            reboot(context);
        }
    }

    private static void reboot(Context context) {
//        try {
//            Log.d("AppWatchdog", "try to reboot");
//
//
//            Process p = Runtime.getRuntime().exec("su");
//            DataOutputStream os = new DataOutputStream(p.getOutputStream());
//            os.writeBytes("reboot\n");
//            os.flush();
//            os.close();
//        } catch (Exception ignored) {
//        }
        try {
            Log.d("AppWatchdog", "try to reboot");
            Runtime.getRuntime().exec("reboot");
        } catch (IOException e) {
            e.printStackTrace();

        }
    }
}
