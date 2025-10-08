package com.mipad.touchpanelcontrol;

import android.os.Bundle;
import android.widget.CompoundButton;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private Switch penEnableSwitch;
    private Switch penUpdateSwitch;
    private Spinner keyboardSpinner;
    private Switch gameModeSwitch;
    private TextView penEnableStatus;
    private TextView penUpdateStatus;
    private TextView keyboardStatus;
    private TextView gameModeStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        
        // 处理系统栏Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 初始化视图
        initViews();
        
        // 检查文件是否存在并更新UI
        checkFilesAndUpdateUI();
        
        // 设置监听器
        setupListeners();

        // 检查Root状态并提示
        if (!RootUtils.isRooted() && !hasSystemPermission()) {
            Toast.makeText(this, "未获取系统权限，部分功能可能无法使用。请授予Root权限或安装到系统分区。", Toast.LENGTH_LONG).show();
        }
    }

    // 简单判断是否有系统权限（通过安装路径）
    private boolean hasSystemPermission() {
        String installPath = getPackageCodePath();
        return installPath.startsWith("/system/");
    }

    private void initViews() {
        penEnableSwitch = findViewById(R.id.pen_enable_switch);
        penUpdateSwitch = findViewById(R.id.pen_update_switch);
        keyboardSpinner = findViewById(R.id.keyboard_spinner);
        gameModeSwitch = findViewById(R.id.game_mode_switch);
        
        penEnableStatus = findViewById(R.id.pen_enable_status);
        penUpdateStatus = findViewById(R.id.pen_update_status);
        keyboardStatus = findViewById(R.id.keyboard_status);
        gameModeStatus = findViewById(R.id.game_mode_status);
    }

    private void checkFilesAndUpdateUI() {
        // 检查手写笔开关文件
        if (TouchPanelController.fileExists(TouchPanelController.PEN_ENABLE_PATH)) {
            penEnableStatus.setText(R.string.file_exists);
            String value = TouchPanelController.readValue(TouchPanelController.PEN_ENABLE_PATH);
            penEnableSwitch.setChecked("1".equals(value));
        } else {
            penEnableStatus.setText(R.string.file_not_exists);
            penEnableSwitch.setEnabled(false);
        }
        
        // 检查手写笔驱动文件
        if (TouchPanelController.fileExists(TouchPanelController.PEN_UPDATE_PATH)) {
            penUpdateStatus.setText(R.string.file_exists);
            String value = TouchPanelController.readValue(TouchPanelController.PEN_UPDATE_PATH);
            penUpdateSwitch.setChecked("1".equals(value));
        } else {
            penUpdateStatus.setText(R.string.file_not_exists);
            penUpdateSwitch.setEnabled(false);
        }
        
        // 检查键盘文件
        if (TouchPanelController.fileExists(TouchPanelController.KEYBOARD_PATH)) {
            keyboardStatus.setText(R.string.file_exists);
            String value = TouchPanelController.readValue(TouchPanelController.KEYBOARD_PATH);
            try {
                int intValue = Integer.parseInt(value);
                if (intValue >= 0 && intValue <= 3) {
                    keyboardSpinner.setSelection(intValue);
                }
            } catch (NumberFormatException e) {
                // 忽略格式错误
            }
        } else {
            keyboardStatus.setText(R.string.file_not_exists);
            keyboardSpinner.setEnabled(false);
        }
        
        // 检查游戏模式文件
        if (TouchPanelController.fileExists(TouchPanelController.GAME_MODE_PATH)) {
            gameModeStatus.setText(R.string.file_exists);
            String value = TouchPanelController.readValue(TouchPanelController.GAME_MODE_PATH);
            gameModeSwitch.setChecked("1".equals(value));
        } else {
            gameModeStatus.setText(R.string.file_not_exists);
            gameModeSwitch.setEnabled(false);
        }
    }

    private void setupListeners() {
        // 手写笔开关监听器
        penEnableSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            boolean success = TouchPanelController.writeValue(
                    TouchPanelController.PEN_ENABLE_PATH, 
                    isChecked ? "1" : "0");
            if (!success) {
                Toast.makeText(this, R.string.operation_failed, Toast.LENGTH_SHORT).show();
                // 回滚状态
                buttonView.setChecked(!isChecked);
            }
        });
        
        // 手写笔驱动监听器
        penUpdateSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            boolean success = TouchPanelController.writeValue(
                    TouchPanelController.PEN_UPDATE_PATH, 
                    isChecked ? "1" : "0");
            if (!success) {
                Toast.makeText(this, R.string.operation_failed, Toast.LENGTH_SHORT).show();
                // 回滚状态
                buttonView.setChecked(!isChecked);
            } else if (isChecked) {
                Toast.makeText(this, R.string.pen_update_note, Toast.LENGTH_LONG).show();
            }
        });
        
        // 键盘状态监听器
        keyboardSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                boolean success = TouchPanelController.writeValue(
                        TouchPanelController.KEYBOARD_PATH, 
                        String.valueOf(position));
                if (!success) {
                    Toast.makeText(MainActivity.this, R.string.operation_failed, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        
        // 游戏模式监听器
        gameModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            boolean success = TouchPanelController.writeValue(
                    TouchPanelController.GAME_MODE_PATH, 
                    isChecked ? "1" : "0");
            if (!success) {
                Toast.makeText(this, R.string.operation_failed, Toast.LENGTH_SHORT).show();
                // 回滚状态
                buttonView.setChecked(!isChecked);
            } else if (isChecked) {
                Toast.makeText(this, R.string.game_mode_note, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // 刷新状态
        checkFilesAndUpdateUI();
    }
}