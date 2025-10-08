package com.mipad.touchpanelcontrol;

import android.content.ContentResolver;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class HideGestureLineTileService extends TileService {
    private static final String TAG = "HideGestureLineTileService";
    private static final String HIDE_GESTURE_LINE_SETTING = "hide_gesture_line";

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTileState();
    }

    @Override
    public void onClick() {
        super.onClick();
        Tile tile = getQsTile();
        if (tile == null) return;

        // 切换状态
        boolean isActive = tile.getState() == Tile.STATE_ACTIVE;
        String newValue = isActive ? "0" : "1";

        boolean success = setGlobalSetting(newValue);

        if (success) {
            String actualValue = getGlobalSetting();
            tile.setState("1".equals(actualValue) ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }

    private void updateTileState() {
        Tile tile = getQsTile();
        if (tile == null) return;

        // 读取当前状态
        String value = getGlobalSetting();
        if ("1".equals(value)) {
            tile.setState(Tile.STATE_ACTIVE);
        } else if ("0".equals(value)) {
            tile.setState(Tile.STATE_INACTIVE);
        } else {
            tile.setState(Tile.STATE_UNAVAILABLE);
        }

        tile.updateTile();
    }

    private String getGlobalSetting() {
        try {
            ContentResolver resolver = getContentResolver();
            return Settings.Global.getString(resolver, HIDE_GESTURE_LINE_SETTING);
        } catch (Exception e) {
            // 尝试使用Root命令读取
            if (RootUtils.isRooted()) {
                String result = RootUtils.executeCommand("settings get global " + HIDE_GESTURE_LINE_SETTING);
                return result != null ? result.trim() : null;
            }
            return null;
        }
    }

    private boolean setGlobalSetting(String value) {
        try {
            ContentResolver resolver = getContentResolver();
            return Settings.Global.putString(resolver, HIDE_GESTURE_LINE_SETTING, value);
        } catch (Exception e) {
            // 尝试使用Root命令写入
            if (RootUtils.isRooted()) {
                String result = RootUtils.executeCommand("settings put global " + HIDE_GESTURE_LINE_SETTING + " " + value);
                return result != null;
            }
            return false;
        }
    }
}