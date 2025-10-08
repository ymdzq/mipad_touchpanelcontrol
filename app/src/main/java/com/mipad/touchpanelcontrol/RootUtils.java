package com.mipad.touchpanelcontrol;

import android.util.Log;
import java.io.DataOutputStream;
import java.io.IOException;

public class RootUtils {
    private static final String TAG = "RootUtils";

    // 检查设备是否已Root
    public static boolean isRooted() {
        return checkRootMethod1() || checkRootMethod2() || checkRootMethod3();
    }

    private static boolean checkRootMethod1() {
        String buildTags = android.os.Build.TAGS;
        return buildTags != null && buildTags.contains("test-keys");
    }

    private static boolean checkRootMethod2() {
        String[] paths = {"/system/app/Superuser.apk", "/sbin/su", "/system/bin/su", 
                         "/system/xbin/su", "/data/local/xbin/su", "/data/local/bin/su", 
                         "/system/sd/xbin/su", "/system/bin/failsafe/su", "/data/local/su"};
        for (String path : paths) {
            if (new java.io.File(path).exists()) return true;
        }
        return false;
    }

    private static boolean checkRootMethod3() {
        return executeCommand("which su") != null;
    }

    // 执行Root命令
    public static String executeCommand(String command) {
        try {
            Process process = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();
            process.waitFor();
            return readInputStream(process.getInputStream());
        } catch (Exception e) {
            Log.e(TAG, "Root command failed: " + e.getMessage());
            return null;
        }
    }

    private static String readInputStream(java.io.InputStream is) throws IOException {
        java.util.Scanner s = new java.util.Scanner(is).useDelimiter("\\A");
        return s.hasNext() ? s.next() : "";
    }
}