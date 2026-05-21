package com.hip.langchain4jdemo.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户偏好设置控制器
 */
@RestController
@RequestMapping("/preference")
@Tag(name = "用户偏好设置", description = "提供用户偏好设置的管理操作")
public class PreferenceController {

    // 模拟用户偏好设置存储
    private static final Map<Integer, Map<String, Object>> USER_PREFERENCES = new HashMap<>();

    static {
        // 初始化默认偏好设置
        Map<String, Object> defaultPrefs = new HashMap<>();
        defaultPrefs.put("theme", "light");
        defaultPrefs.put("notificationSettings", Map.of(
                "deviceStatus", true,
                "environmentAlert", true,
                "systemUpdate", true
        ));
        defaultPrefs.put("homeLayout", "card");
        defaultPrefs.put("navPosition", "bottom");
        defaultPrefs.put("refreshFrequency", 5000);
        defaultPrefs.put("autoRefreshEnabled", true);
        
        // 为用户ID 1设置默认偏好
        USER_PREFERENCES.put(1, defaultPrefs);
    }

    /**
     * 获取用户偏好设置
     * @param userId 用户ID
     * @return 用户偏好设置
     */
    @GetMapping("/get")
    public Map<String, Object> getUserPreferences(@RequestParam int userId) {
        if (USER_PREFERENCES.containsKey(userId)) {
            return USER_PREFERENCES.get(userId);
        }
        
        // 如果用户不存在，返回默认偏好设置
        Map<String, Object> defaultPrefs = new HashMap<>();
        defaultPrefs.put("theme", "light");
        defaultPrefs.put("notificationSettings", Map.of(
                "deviceStatus", true,
                "environmentAlert", true,
                "systemUpdate", true
        ));
        defaultPrefs.put("homeLayout", "card");
        defaultPrefs.put("navPosition", "bottom");
        defaultPrefs.put("refreshFrequency", 5000);
        defaultPrefs.put("autoRefreshEnabled", true);
        
        USER_PREFERENCES.put(userId, defaultPrefs);
        return defaultPrefs;
    }

    /**
     * 更新用户主题设置
     * @param userId 用户ID
     * @param theme 主题类型
     * @return 更新结果
     */
    @PostMapping("/theme/update")
    public Map<String, Object> updateTheme(@RequestParam int userId, @RequestParam String theme) {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> preferences = USER_PREFERENCES.computeIfAbsent(userId, k -> new HashMap<>());
        preferences.put("theme", theme);
        
        result.put("success", true);
        result.put("message", "主题设置更新成功");
        result.put("theme", theme);
        
        return result;
    }

    /**
     * 更新用户通知设置
     * @param userId 用户ID
     * @param deviceStatus 设备状态通知
     * @param environmentAlert 环境异常通知
     * @param systemUpdate 系统更新通知
     * @return 更新结果
     */
    @PostMapping("/notification/update")
    public Map<String, Object> updateNotificationSettings(
            @RequestParam int userId,
            @RequestParam boolean deviceStatus,
            @RequestParam boolean environmentAlert,
            @RequestParam boolean systemUpdate) {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> preferences = USER_PREFERENCES.computeIfAbsent(userId, k -> new HashMap<>());
        Map<String, Boolean> notificationSettings = new HashMap<>();
        notificationSettings.put("deviceStatus", deviceStatus);
        notificationSettings.put("environmentAlert", environmentAlert);
        notificationSettings.put("systemUpdate", systemUpdate);
        preferences.put("notificationSettings", notificationSettings);
        
        result.put("success", true);
        result.put("message", "通知设置更新成功");
        result.put("notificationSettings", notificationSettings);
        
        return result;
    }

    /**
     * 更新用户界面布局设置
     * @param userId 用户ID
     * @param homeLayout 首页布局
     * @param navPosition 导航栏位置
     * @return 更新结果
     */
    @PostMapping("/layout/update")
    public Map<String, Object> updateLayoutSettings(
            @RequestParam int userId,
            @RequestParam String homeLayout,
            @RequestParam String navPosition) {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> preferences = USER_PREFERENCES.computeIfAbsent(userId, k -> new HashMap<>());
        preferences.put("homeLayout", homeLayout);
        preferences.put("navPosition", navPosition);
        
        result.put("success", true);
        result.put("message", "界面布局设置更新成功");
        result.put("homeLayout", homeLayout);
        result.put("navPosition", navPosition);
        
        return result;
    }

    /**
     * 更新用户数据刷新设置
     * @param userId 用户ID
     * @param refreshFrequency 刷新频率
     * @param autoRefreshEnabled 自动刷新是否启用
     * @return 更新结果
     */
    @PostMapping("/refresh/update")
    public Map<String, Object> updateRefreshSettings(
            @RequestParam int userId,
            @RequestParam int refreshFrequency,
            @RequestParam boolean autoRefreshEnabled) {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> preferences = USER_PREFERENCES.computeIfAbsent(userId, k -> new HashMap<>());
        preferences.put("refreshFrequency", refreshFrequency);
        preferences.put("autoRefreshEnabled", autoRefreshEnabled);
        
        result.put("success", true);
        result.put("message", "数据刷新设置更新成功");
        result.put("refreshFrequency", refreshFrequency);
        result.put("autoRefreshEnabled", autoRefreshEnabled);
        
        return result;
    }

    /**
     * 批量更新用户偏好设置
     * @param userId 用户ID
     * @param preferences 偏好设置
     * @return 更新结果
     */
    @PostMapping("/batch/update")
    public Map<String, Object> batchUpdatePreferences(
            @RequestParam int userId,
            @RequestBody Map<String, Object> preferences) {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> userPrefs = USER_PREFERENCES.computeIfAbsent(userId, k -> new HashMap<>());
        userPrefs.putAll(preferences);
        
        result.put("success", true);
        result.put("message", "偏好设置批量更新成功");
        result.put("preferences", userPrefs);
        
        return result;
    }

    /**
     * 重置用户偏好设置为默认值
     * @param userId 用户ID
     * @return 重置结果
     */
    @PostMapping("/reset")
    public Map<String, Object> resetPreferences(@RequestParam int userId) {
        Map<String, Object> result = new HashMap<>();
        
        Map<String, Object> defaultPrefs = new HashMap<>();
        defaultPrefs.put("theme", "light");
        defaultPrefs.put("notificationSettings", Map.of(
                "deviceStatus", true,
                "environmentAlert", true,
                "systemUpdate", true
        ));
        defaultPrefs.put("homeLayout", "card");
        defaultPrefs.put("navPosition", "bottom");
        defaultPrefs.put("refreshFrequency", 5000);
        defaultPrefs.put("autoRefreshEnabled", true);
        
        USER_PREFERENCES.put(userId, defaultPrefs);
        
        result.put("success", true);
        result.put("message", "偏好设置已重置为默认值");
        result.put("preferences", defaultPrefs);
        
        return result;
    }
}
