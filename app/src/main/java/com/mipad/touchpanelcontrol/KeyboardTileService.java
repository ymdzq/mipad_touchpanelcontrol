package com.mipad.touchpanelcontrol;

import android.app.AlertDialog;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;

public class KeyboardTileService extends TileService {
    private static final String TAG = "KeyboardTileService";
    private AlertDialog currentDialog; // 保存当前对话框引用

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTileState();
    }

    @Override
    public void onClick() {
        super.onClick();
        
        // 检查文件是否存在
        if (!TouchPanelController.fileExists(TouchPanelController.KEYBOARD_PATH)) {
            updateTileState();
            return;
        }

    // 切换状态
    String currentValue = TouchPanelController.readValue(TouchPanelController.KEYBOARD_PATH);
    String newValue = "0".equals(currentValue) ? "1" : "0";
    TouchPanelController.writeValue(TouchPanelController.KEYBOARD_PATH, newValue);
    updateTileState();
}

    private void updateTileState() {
        Tile tile = getQsTile();
        if (tile == null) return;

        // 检查文件是否存在
        if (!TouchPanelController.fileExists(TouchPanelController.KEYBOARD_PATH)) {
            tile.setState(Tile.STATE_UNAVAILABLE);
            tile.updateTile();
            return;
        }

        // 读取当前状态
        String value = TouchPanelController.readValue(TouchPanelController.KEYBOARD_PATH);
        tile.setSubtitle(getKeyboardModeText(value));
        tile.setState("1".equals(value) ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.updateTile();
    }
    
    private String getKeyboardModeText(String value) {
        String[] modes = getResources().getStringArray(R.array.keyboard_modes);
        try {
            int index = Integer.parseInt(value);
            if (index >= 0 && index < modes.length) {
                return modes[index];
            }
        } catch (NumberFormatException e) {
            // 忽略格式错误
        }
        return getString(R.string.unknown);
    }
    
    // 关闭当前对话框
    private void dismissCurrentDialog() {
        if (currentDialog != null && currentDialog.isShowing()) {
            currentDialog.dismiss();
            currentDialog = null;
        }
    }
}