package com.mipad.touchpanelcontrol;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

public class PenUpdateTileService extends TileService {
    private static final String TAG = "PenUpdateTileService";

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
                TouchPanelController.PEN_UPDATE_PATH, newValue);
        
        if (success) {
            String actualValue = TouchPanelController.readValue(TouchPanelController.PEN_UPDATE_PATH);
            tile.setState("1".equals(actualValue) ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            tile.updateTile();
            
            if (!isActive) {
                showToast(R.string.pen_update_note);
            }
        }
    }

    private void updateTileState() {
        Tile tile = getQsTile();
        if (tile == null) return;

        // 检查文件是否存在
        if (!TouchPanelController.fileExists(TouchPanelController.PEN_UPDATE_PATH)) {
            tile.setState(Tile.STATE_UNAVAILABLE);
            tile.updateTile();
            return;
        }

        // 读取当前状态
        String value = TouchPanelController.readValue(TouchPanelController.PEN_UPDATE_PATH);
        if ("1".equals(value)) {
            tile.setState(Tile.STATE_ACTIVE);
        } else {
            tile.setState(Tile.STATE_INACTIVE);
        }
        
        tile.updateTile();
    }
    
    private void showToast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_LONG).show();
    }
}