package com.hip.langchain4jdemo.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设备管理控制器
 */
@RestController
@RequestMapping("/device")
@Tag(name = "设备管理", description = "提供设备的增删改查操作")
public class DeviceController {

    // 设备分组
    private static final List<Map<String, Object>> DEVICE_GROUPS = new ArrayList<>();
    
    // 设备列表
    private static final List<Map<String, Object>> DEVICES = new ArrayList<>();
    
    // 设备操作历史
    private static final List<Map<String, Object>> DEVICE_HISTORY = new ArrayList<>();
    
    static {
        // 初始化设备分组
        Map<String, Object> group1 = new HashMap<>();
        group1.put("id", "all");
        group1.put("name", "全部设备");
        DEVICE_GROUPS.add(group1);
        
        Map<String, Object> group2 = new HashMap<>();
        group2.put("id", "living-room");
        group2.put("name", "客厅");
        DEVICE_GROUPS.add(group2);
        
        Map<String, Object> group3 = new HashMap<>();
        group3.put("id", "bedroom");
        group3.put("name", "卧室");
        DEVICE_GROUPS.add(group3);
        
        Map<String, Object> group4 = new HashMap<>();
        group4.put("id", "kitchen");
        group4.put("name", "厨房");
        DEVICE_GROUPS.add(group4);
        
        // 初始化设备列表
        Map<String, Object> device1 = new HashMap<>();
        device1.put("id", 1);
        device1.put("name", "RGB灯");
        device1.put("type", "rgbLight");
        device1.put("group", "living-room");
        device1.put("status", "online");
        device1.put("icon", "💡");
        DEVICES.add(device1);
        
        Map<String, Object> device2 = new HashMap<>();
        device2.put("id", 2);
        device2.put("name", "交通灯");
        device2.put("type", "trafficLight");
        device2.put("group", "living-room");
        device2.put("status", "online");
        device2.put("icon", "🚦");
        DEVICES.add(device2);
        
        Map<String, Object> device3 = new HashMap<>();
        device3.put("id", 3);
        device3.put("name", "舵机");
        device3.put("type", "steering");
        device3.put("group", "bedroom");
        device3.put("status", "online");
        device3.put("icon", "🔄");
        DEVICES.add(device3);
        
        Map<String, Object> device4 = new HashMap<>();
        device4.put("id", 4);
        device4.put("name", "TTS语音");
        device4.put("type", "tts");
        device4.put("group", "all");
        device4.put("status", "online");
        device4.put("icon", "🔊");
        DEVICES.add(device4);
    }

    /**
     * 获取设备分组列表
     * @return 设备分组列表
     */
    @GetMapping("/groups")
    public List<Map<String, Object>> getDeviceGroups() {
        return DEVICE_GROUPS;
    }

    /**
     * 获取设备列表
     * @param groupId 分组ID（可选）
     * @return 设备列表
     */
    @GetMapping("/list")
    public List<Map<String, Object>> getDevices(@RequestParam(required = false) String groupId) {
        if (groupId == null || "all".equals(groupId)) {
            return DEVICES;
        }
        List<Map<String, Object>> filteredDevices = new ArrayList<>();
        for (Map<String, Object> device : DEVICES) {
            if (groupId.equals(device.get("group"))) {
                filteredDevices.add(device);
            }
        }
        return filteredDevices;
    }

    /**
     * 获取设备详情
     * @param deviceId 设备ID
     * @return 设备详情
     */
    @GetMapping("/detail")
    public Map<String, Object> getDeviceDetail(@RequestParam int deviceId) {
        for (Map<String, Object> device : DEVICES) {
            if (deviceId == (int) device.get("id")) {
                return device;
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", "设备不存在");
        return result;
    }

    /**
     * 添加设备
     * @param name 设备名称
     * @param type 设备类型
     * @param group 设备分组
     * @param icon 设备图标
     * @return 添加结果
     */
    @PostMapping("/add")
    public Map<String, Object> addDevice(
            @RequestParam String name,
            @RequestParam String type,
            @RequestParam String group,
            @RequestParam(required = false) String icon) {
        Map<String, Object> result = new HashMap<>();
        
        // 生成设备ID
        int deviceId = DEVICES.size() + 1;
        
        // 创建新设备
        Map<String, Object> newDevice = new HashMap<>();
        newDevice.put("id", deviceId);
        newDevice.put("name", name);
        newDevice.put("type", type);
        newDevice.put("group", group);
        newDevice.put("status", "online");
        newDevice.put("icon", icon != null ? icon : "📱");
        
        DEVICES.add(newDevice);
        
        // 记录操作历史
        recordDeviceHistory(deviceId, "添加设备", "成功");
        
        result.put("success", true);
        result.put("message", "设备添加成功");
        result.put("device", newDevice);
        
        return result;
    }

    /**
     * 更新设备信息
     * @param deviceId 设备ID
     * @param name 设备名称
     * @param group 设备分组
     * @param icon 设备图标
     * @return 更新结果
     */
    @PostMapping("/update")
    public Map<String, Object> updateDevice(
            @RequestParam int deviceId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String group,
            @RequestParam(required = false) String icon) {
        Map<String, Object> result = new HashMap<>();
        
        for (Map<String, Object> device : DEVICES) {
            if (deviceId == (int) device.get("id")) {
                if (name != null) {
                    device.put("name", name);
                }
                if (group != null) {
                    device.put("group", group);
                }
                if (icon != null) {
                    device.put("icon", icon);
                }
                
                // 记录操作历史
                recordDeviceHistory(deviceId, "更新设备信息", "成功");
                
                result.put("success", true);
                result.put("message", "设备更新成功");
                result.put("device", device);
                return result;
            }
        }
        
        result.put("success", false);
        result.put("message", "设备不存在");
        return result;
    }

    /**
     * 删除设备
     * @param deviceId 设备ID
     * @return 删除结果
     */
    @PostMapping("/delete")
    public Map<String, Object> deleteDevice(@RequestParam int deviceId) {
        Map<String, Object> result = new HashMap<>();
        
        for (int i = 0; i < DEVICES.size(); i++) {
            if (deviceId == (int) DEVICES.get(i).get("id")) {
                DEVICES.remove(i);
                
                // 记录操作历史
                recordDeviceHistory(deviceId, "删除设备", "成功");
                
                result.put("success", true);
                result.put("message", "设备删除成功");
                return result;
            }
        }
        
        result.put("success", false);
        result.put("message", "设备不存在");
        return result;
    }

    /**
     * 批量删除设备
     * @param deviceIds 设备ID列表
     * @return 删除结果
     */
    @PostMapping("/batch/delete")
    public Map<String, Object> batchDeleteDevices(@RequestParam List<Integer> deviceIds) {
        Map<String, Object> result = new HashMap<>();
        int deletedCount = 0;
        
        for (Integer deviceId : deviceIds) {
            for (int i = 0; i < DEVICES.size(); i++) {
                if (deviceId == (int) DEVICES.get(i).get("id")) {
                    DEVICES.remove(i);
                    deletedCount++;
                    
                    // 记录操作历史
                    recordDeviceHistory(deviceId, "批量删除设备", "成功");
                    break;
                }
            }
        }
        
        result.put("success", true);
        result.put("message", "批量删除成功" + deletedCount + "个设备");
        result.put("deletedCount", deletedCount);
        
        return result;
    }

    /**
     * 更新设备状态
     * @param deviceId 设备ID
     * @param status 设备状态
     * @return 更新结果
     */
    @PostMapping("/status/update")
    public Map<String, Object> updateDeviceStatus(@RequestParam int deviceId, @RequestParam String status) {
        Map<String, Object> result = new HashMap<>();
        
        for (Map<String, Object> device : DEVICES) {
            if (deviceId == (int) device.get("id")) {
                device.put("status", status);
                
                // 记录操作历史
                recordDeviceHistory(deviceId, "更新设备状态", "成功");
                
                result.put("success", true);
                result.put("message", "设备状态更新成功");
                result.put("device", device);
                return result;
            }
        }
        
        result.put("success", false);
        result.put("message", "设备不存在");
        return result;
    }

    /**
     * 批量更新设备状态
     * @param deviceIds 设备ID列表
     * @param status 设备状态
     * @return 更新结果
     */
    @PostMapping("/batch/status/update")
    public Map<String, Object> batchUpdateDeviceStatus(@RequestParam List<Integer> deviceIds, @RequestParam String status) {
        Map<String, Object> result = new HashMap<>();
        int updatedCount = 0;
        
        for (Integer deviceId : deviceIds) {
            for (Map<String, Object> device : DEVICES) {
                if (deviceId == (int) device.get("id")) {
                    device.put("status", status);
                    updatedCount++;
                    
                    // 记录操作历史
                    recordDeviceHistory(deviceId, "批量更新设备状态", "成功");
                    break;
                }
            }
        }
        
        result.put("success", true);
        result.put("message", "批量更新成功" + updatedCount + "个设备状态");
        result.put("updatedCount", updatedCount);
        
        return result;
    }

    /**
     * 获取设备操作历史
     * @param deviceId 设备ID（可选）
     * @param limit 限制数量（可选）
     * @return 操作历史
     */
    @GetMapping("/history")
    public List<Map<String, Object>> getDeviceHistory(
            @RequestParam(required = false) Integer deviceId,
            @RequestParam(required = false, defaultValue = "20") int limit) {
        List<Map<String, Object>> history = new ArrayList<>();
        
        if (deviceId != null) {
            for (Map<String, Object> record : DEVICE_HISTORY) {
                if (deviceId == (int) record.get("deviceId")) {
                    history.add(record);
                }
            }
        } else {
            history.addAll(DEVICE_HISTORY);
        }
        
        // 限制返回数量
        if (history.size() > limit) {
            return history.subList(0, limit);
        }
        
        return history;
    }

    /**
     * 记录设备操作历史
     * @param deviceId 设备ID
     * @param action 操作类型
     * @param result 操作结果
     */
    private void recordDeviceHistory(int deviceId, String action, String result) {
        Map<String, Object> record = new HashMap<>();
        record.put("deviceId", deviceId);
        record.put("action", action);
        record.put("result", result);
        record.put("timestamp", System.currentTimeMillis());
        DEVICE_HISTORY.add(0, record); // 添加到列表开头
        
        // 限制历史记录数量
        if (DEVICE_HISTORY.size() > 100) {
            DEVICE_HISTORY.remove(DEVICE_HISTORY.size() - 1);
        }
    }
}
