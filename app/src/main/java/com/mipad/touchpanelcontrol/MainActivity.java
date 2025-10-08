package com.mipad.touchpanelcontrol;

import android.os.Bundle;
import android.os.FileObserver;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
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

    private static final String TAG = "MainActivity";
    private static final String WORKBENCH_MODE_SETTING = "miui_dkt_mode";
    private static final String HIDE_GESTURE_LINE_SETTING = "hide_gesture_line";
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Switch penEnableSwitch;
    private Switch penUpdateSwitch;
    private Spinner keyboardSpinner;
    private Switch gameModeSwitch;
    private TextView penEnableStatus;
    private TextView penUpdateStatus;
    private TextView keyboardStatus;
    private TextView gameModeStatus;
    private FileObserver gameModeObserver;
    private FileObserver penEnableObserver;
    private FileObserver penUpdateObserver;
    private FileObserver keyboardObserver;
    private Switch workbenchModeSwitch;
    private Switch hideGestureLineSwitch;
    private TextView workbenchModeStatus;
    private TextView hideGestureLineStatus;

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

        // 初始化文件监听
        setupFileObservers();


        // 检查Root状态并提示
        if (!RootUtils.isRooted() && !hasSystemPermission()) {
            Toast.makeText(this, "未获取系统权限，部分功能可能无法使用。请授予Root权限或安装到系统分区。", Toast.LENGTH_LONG).show();
        }
    }

    private void setupFileObservers() {
        // 监听游戏模式文件
        gameModeObserver = new FileObserver(TouchPanelController.GAME_MODE_PATH) {
            @Override
            public void onEvent(int event, String path) {
                if (event == FileObserver.MODIFY) {
                    mainHandler.post(() -> checkFilesAndUpdateUI());
                }
            }
        };
        gameModeObserver.startWatching();

        // 监听手写笔开关文件
        penEnableObserver = new FileObserver(TouchPanelController.PEN_ENABLE_PATH) {
            @Override
            public void onEvent(int event, String path) {
                if (event == FileObserver.MODIFY) {
                    mainHandler.post(() -> checkFilesAndUpdateUI());
                }
            }
        };
        penEnableObserver.startWatching();

        // 监听手写笔驱动文件
        penUpdateObserver = new FileObserver(TouchPanelController.PEN_UPDATE_PATH) {
            @Override
            public void onEvent(int event, String path) {
                if (event == FileObserver.MODIFY) {
                    mainHandler.post(() -> checkFilesAndUpdateUI());
                }
            }
        };
        penUpdateObserver.startWatching();

        // 监听键盘文件
        keyboardObserver = new FileObserver(TouchPanelController.KEYBOARD_PATH) {
            @Override
            public void onEvent(int event, String path) {
                if (event == FileObserver.MODIFY) {
                    mainHandler.post(() -> checkFilesAndUpdateUI());
                }
            }
        };
        keyboardObserver.startWatching();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 停止监听，避免内存泄漏
        if (gameModeObserver != null) gameModeObserver.stopWatching();
        if (penEnableObserver != null) penEnableObserver.stopWatching();
        if (penUpdateObserver != null) penUpdateObserver.stopWatching();
        if (keyboardObserver != null) keyboardObserver.stopWatching();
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

        workbenchModeSwitch = findViewById(R.id.workbench_mode_switch);
        hideGestureLineSwitch = findViewById(R.id.hide_gesture_line_switch);
        workbenchModeStatus = findViewById(R.id.workbench_mode_status);
        hideGestureLineStatus = findViewById(R.id.hide_gesture_line_status);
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

// 检查工作台模式
        String workbenchValue = getSystemSetting(WORKBENCH_MODE_SETTING);
        if (workbenchValue != null) {
            workbenchModeStatus.setText(R.string.file_exists);
            workbenchModeSwitch.setChecked("1".equals(workbenchValue));
        } else {
            workbenchModeStatus.setText(R.string.file_not_exists);
            workbenchModeSwitch.setEnabled(false);
        }

// 检查手势提示线
        String gestureLineValue = getGlobalSetting(HIDE_GESTURE_LINE_SETTING);
        if (gestureLineValue != null) {
            hideGestureLineStatus.setText(R.string.file_exists);
            hideGestureLineSwitch.setChecked("1".equals(gestureLineValue));
        } else {
            hideGestureLineStatus.setText(R.string.file_not_exists);
            hideGestureLineSwitch.setEnabled(false);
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
            } else {
                // 成功开启或关闭时执行屏幕开关操作
                performScreenOffAndOn();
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
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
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
            } else {
                // 成功开启或关闭时执行屏幕开关操作
                performScreenOffAndOn();
            }
        });

// 工作台模式监听器
        workbenchModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            boolean success = setSystemSetting(WORKBENCH_MODE_SETTING, isChecked ? "1" : "0");
            if (!success) {
                Toast.makeText(this, R.string.operation_failed, Toast.LENGTH_SHORT).show();
                // 回滚状态
                buttonView.setChecked(!isChecked);
            }
        });

// 隐藏手势提示线监听器
        hideGestureLineSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            boolean success = setGlobalSetting(HIDE_GESTURE_LINE_SETTING, isChecked ? "1" : "0");
            if (!success) {
                Toast.makeText(this, R.string.operation_failed, Toast.LENGTH_SHORT).show();
                // 回滚状态
                buttonView.setChecked(!isChecked);
            }
        });
    }

    // 新增屏幕开关操作方法
    private void performScreenOffAndOn() {
        new Thread(() -> {
            // 关闭屏幕
            RootUtils.executeCommand("input keyevent 26");
            try {
                // 等待1秒
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            // 点亮屏幕
            RootUtils.executeCommand("input keyevent 224");
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 刷新状态
        checkFilesAndUpdateUI();
    }

    // 读取系统设置值
    private String getSystemSetting(String key) {
        try {
            return Settings.System.getString(getContentResolver(), key);
        } catch (Exception e) {
            Log.e(TAG, "Failed to read system setting: " + key, e);
            // 如果普通读取失败，尝试使用Root命令读取
            if (RootUtils.isRooted()) {
                String result = RootUtils.executeCommand("settings get system " + key);
                return result != null ? result.trim() : null;
            }
            return null;
        }
    }

    // 写入系统设置值
    private boolean setSystemSetting(String key, String value) {
        try {
            return Settings.System.putString(getContentResolver(), key, value);
        } catch (Exception e) {
            Log.e(TAG, "Failed to write system setting: " + key, e);
            // 如果普通写入失败，尝试使用Root命令写入
            if (RootUtils.isRooted()) {
                String result = RootUtils.executeCommand("settings put system " + key + " " + value);
                return result != null;
            }
            return false;
        }
    }

    // 读取全局设置值
    private String getGlobalSetting(String key) {
        try {
            return Settings.Global.getString(getContentResolver(), key);
        } catch (Exception e) {
            Log.e(TAG, "Failed to read global setting: " + key, e);
            // 如果普通读取失败，尝试使用Root命令读取
            if (RootUtils.isRooted()) {
                String result = RootUtils.executeCommand("settings get global " + key);
                return result != null ? result.trim() : null;
            }
            return null;
        }
    }

    // 写入全局设置值
    private boolean setGlobalSetting(String key, String value) {
        try {
            return Settings.Global.putString(getContentResolver(), key, value);
        } catch (Exception e) {
            Log.e(TAG, "Failed to write global setting: " + key, e);
            // 如果普通写入失败，尝试使用Root命令写入
            if (RootUtils.isRooted()) {
                String result = RootUtils.executeCommand("settings put global " + key + " " + value);
                return result != null;
            }
            return false;
        }
    }
}