package com.mipad.touchpanelcontrol;

import android.content.ContentResolver;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class WorkbenchModeTileService extends TileService {
    private static final String TAG = "WorkbenchModeTileService";
    private static final String WORKBENCH_MODE_SETTING = "miui_dkt_mode";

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

        boolean success = setSystemSetting(newValue);

        if (success) {
            String actualValue = getSystemSetting();
            tile.setState("1".equals(actualValue) ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }

    private void updateTileState() {
        Tile tile = getQsTile();
        if (tile == null) return;

        // 读取当前状态
        String value = getSystemSetting();
        if ("1".equals(value)) {
            tile.setState(Tile.STATE_ACTIVE);
        } else if ("0".equals(value)) {
            tile.setState(Tile.STATE_INACTIVE);
        } else {
            tile.setState(Tile.STATE_UNAVAILABLE);
        }

        tile.updateTile();
    }

    private String getSystemSetting() {
        try {
            ContentResolver resolver = getContentResolver();
            return Settings.System.getString(resolver, WORKBENCH_MODE_SETTING);
        } catch (Exception e) {
            // 尝试使用Root命令读取
            if (RootUtils.isRooted()) {
                String result = RootUtils.executeCommand("settings get system " + WORKBENCH_MODE_SETTING);
                return result != null ? result.trim() : null;
            }
            return null;
        }
    }

    private boolean setSystemSetting(String value) {
        try {
            ContentResolver resolver = getContentResolver();
            return Settings.System.putString(resolver, WORKBENCH_MODE_SETTING, value);
        } catch (Exception e) {
            // 尝试使用Root命令写入
            if (RootUtils.isRooted()) {
                String result = RootUtils.executeCommand("settings put system " + WORKBENCH_MODE_SETTING + " " + value);
                return result != null;
            }
            return false;
        }
    }
}