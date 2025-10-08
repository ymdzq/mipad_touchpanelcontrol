package com.mipad.touchpanelcontrol;

import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class TouchPanelController {
    private static final String TAG = "TouchPanelController";
    
    // 文件路径常量
    public static final String GAME_MODE_PATH = "/sys/touchpanel/game_mode";
    public static final String KEYBOARD_PATH = "/sys/touchpanel/keyboard";
    public static final String PEN_ENABLE_PATH = "/sys/touchpanel/pen_enable";
    public static final String PEN_UPDATE_PATH = "/sys/touchpanel/pen_update";
    
    // 写入值到指定文件
    public static boolean writeValue(String filePath, String value) {
        if (filePath == null || value == null) {
            Log.e(TAG, "File path or value is null");
            return false;
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            Log.e(TAG, "File not exists: " + filePath);
            return false;
        }
        
        FileOutputStream fos = null;
        try {
            fos = new FileOutputStream(file);
            fos.write(value.getBytes());
            fos.flush();
            Log.d(TAG, "Successfully wrote " + value + " to " + filePath);
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Failed to write to " + filePath + ": " + e.getMessage());
            return false;
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    Log.e(TAG, "Failed to close stream: " + e.getMessage());
                }
            }
        }
    }
    
    // 从指定文件读取值
    public static String readValue(String filePath) {
        if (filePath == null) {
            Log.e(TAG, "File path is null");
            return null;
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            Log.e(TAG, "File not exists: " + filePath);
            return null;
        }
        
        FileInputStream fis = null;
        try {
            fis = new FileInputStream(file);
            byte[] buffer = new byte[1024];
            int length = fis.read(buffer);
            return new String(buffer, 0, length).trim();
        } catch (IOException e) {
            Log.e(TAG, "Failed to read from " + filePath + ": " + e.getMessage());
            return null;
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    Log.e(TAG, "Failed to close stream: " + e.getMessage());
                }
            }
        }
    }
    
    // 检查文件是否存在
    public static boolean fileExists(String filePath) {
        if (filePath == null) return false;
        return new File(filePath).exists();
    }
}