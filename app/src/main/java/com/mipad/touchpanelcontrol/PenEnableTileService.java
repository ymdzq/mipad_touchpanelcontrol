package com.mipad.touchpanelcontrol;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class PenEnableTileService extends TileService {
    private static final String TAG = "PenEnableTileService";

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
        
        boolean success = TouchPanelController.writeValue(
                TouchPanelController.PEN_ENABLE_PATH, newValue);
        
        if (success) {
            String actualValue = TouchPanelController.readValue(TouchPanelController.PEN_ENABLE_PATH);
            tile.setState("1".equals(actualValue) ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            tile.updateTile();
        }
    }

    private void updateTileState() {
        Tile tile = getQsTile();
        if (tile == null) return;

        // 检查文件是否存在
        if (!TouchPanelController.fileExists(TouchPanelController.PEN_ENABLE_PATH)) {
            tile.setState(Tile.STATE_UNAVAILABLE);
            tile.updateTile();
            return;
        }

        // 读取当前状态
        String value = TouchPanelController.readValue(TouchPanelController.PEN_ENABLE_PATH);
        if ("1".equals(value)) {
            tile.setState(Tile.STATE_ACTIVE);
        } else {
            tile.setState(Tile.STATE_INACTIVE);
        }
        
        tile.updateTile();
    }
}