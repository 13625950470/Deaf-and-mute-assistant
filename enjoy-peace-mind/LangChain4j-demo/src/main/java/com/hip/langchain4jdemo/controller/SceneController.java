package com.hip.langchain4jdemo.controller;

import com.hip.langchain4jdemo.pojo.Scene;
import com.hip.langchain4jdemo.pojo.SceneDevice;
import com.hip.langchain4jdemo.pojo.SceneCommand;
import com.hip.langchain4jdemo.service.SceneService;
import com.hip.langchain4jdemo.context.BaseContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * 场景控制器
 */
@CrossOrigin
@Slf4j
@RestController
@RequestMapping("/api/scene")
public class SceneController {

    @Autowired
    private SceneService sceneService;

    /**
     * 获取推荐场景列表
     */
    @GetMapping("/recommended")
    public ApiResponse<List<Scene>> getRecommendedScenes() {
        log.info("API调用: 获取推荐场景列表");
        try {
            List<Scene> scenes = sceneService.getRecommendedScenes();
            return ApiResponse.success(scenes, "获取推荐场景成功");
        } catch (Exception e) {
            log.error("获取推荐场景失败: {}", e.getMessage());
            return ApiResponse.error("获取推荐场景失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户场景列表
     */
    @GetMapping("/user")
    public ApiResponse<List<Scene>> getUserScenes() {
        log.info("API调用: 获取用户场景列表");
        try {
            List<Scene> scenes = sceneService.getUserScenes();
            return ApiResponse.success(scenes, "获取用户场景成功");
        } catch (Exception e) {
            log.error("获取用户场景失败: {}", e.getMessage());
            return ApiResponse.error("获取用户场景失败: " + e.getMessage());
        }
    }

    /**
     * 执行场景
     */
    @PostMapping("/execute/{sceneId}")
    public ApiResponse<String> executeScene(@PathVariable Integer sceneId) {
        log.info("API调用: 执行场景 - 场景ID: {}", sceneId);
        try {
            String result = sceneService.executeScene(sceneId);
            return ApiResponse.success(result, "场景执行请求已提交");
        } catch (Exception e) {
            log.error("执行场景失败: {}", e.getMessage());
            return ApiResponse.error("执行场景失败: " + e.getMessage());
        }
    }

    /**
     * 创建场景
     */
    @PostMapping
    public ApiResponse<Scene> createScene(@RequestBody Scene scene) {
        log.info("API调用: 创建场景 - 场景名称: {}", scene.getName());
        try {
            Scene createdScene = sceneService.createScene(scene);
            return ApiResponse.success(createdScene, "场景创建成功");
        } catch (Exception e) {
            log.error("创建场景失败: {}", e.getMessage());
            return ApiResponse.error("创建场景失败: " + e.getMessage());
        }
    }

    /**
     * 更新场景
     */
    @PutMapping("/{sceneId}")
    public ApiResponse<Scene> updateScene(@PathVariable Integer sceneId, @RequestBody Scene scene) {
        log.info("API调用: 更新场景 - 场景ID: {}, 场景名称: {}", sceneId, scene.getName());
        try {
            Scene updatedScene = sceneService.updateScene(sceneId, scene);
            return ApiResponse.success(updatedScene, "场景更新成功");
        } catch (Exception e) {
            log.error("更新场景失败: {}", e.getMessage());
            return ApiResponse.error("更新场景失败: " + e.getMessage());
        }
    }

    /**
     * 切换场景状态
     */
    @PutMapping("/{sceneId}/status")
    public ApiResponse<Scene> toggleSceneStatus(@PathVariable Integer sceneId) {
        log.info("API调用: 切换场景状态 - 场景ID: {}", sceneId);
        try {
            Scene scene = sceneService.toggleSceneStatus(sceneId);
            return ApiResponse.success(scene, "场景状态切换成功");
        } catch (Exception e) {
            log.error("切换场景状态失败: {}", e.getMessage());
            return ApiResponse.error("切换场景状态失败: " + e.getMessage());
        }
    }

    /**
     * 添加场景设备
     */
    @PostMapping("/device")
    public ApiResponse<SceneDevice> addSceneDevice(@RequestBody SceneDevice sceneDevice) {
        log.info("API调用: 添加场景设备 - 场景ID: {}, 设备MAC: {}", sceneDevice.getSceneId(), sceneDevice.getDeviceMac());
        try {
            SceneDevice createdSceneDevice = sceneService.addSceneDevice(sceneDevice);
            return ApiResponse.success(createdSceneDevice, "场景设备添加成功");
        } catch (Exception e) {
            log.error("添加场景设备失败: {}", e.getMessage());
            return ApiResponse.error("添加场景设备失败: " + e.getMessage());
        }
    }

    /**
     * 添加场景命令
     */
    @PostMapping("/command")
    public ApiResponse<SceneCommand> addSceneCommand(@RequestBody SceneCommand sceneCommand) {
        log.info("API调用: 添加场景命令 - 场景设备ID: {}, 命令类型: {}", sceneCommand.getSceneDeviceId(), sceneCommand.getCommandType());
        try {
            SceneCommand createdSceneCommand = sceneService.addSceneCommand(sceneCommand);
            return ApiResponse.success(createdSceneCommand, "场景命令添加成功");
        } catch (Exception e) {
            log.error("添加场景命令失败: {}", e.getMessage());
            return ApiResponse.error("添加场景命令失败: " + e.getMessage());
        }
    }

    /**
     * 获取场景详情
     */
    @GetMapping("/{sceneId}")
    public ApiResponse<Scene> getSceneById(@PathVariable Integer sceneId) {
        log.info("API调用: 获取场景详情 - 场景ID: {}", sceneId);
        try {
            // 验证场景是否存在且属于当前用户
            Scene scene = sceneService.getSceneById(sceneId);
            return ApiResponse.success(scene, "获取场景详情成功");
        } catch (Exception e) {
            log.error("获取场景详情失败: {}", e.getMessage());
            return ApiResponse.error("获取场景详情失败: " + e.getMessage());
        }
    }

    /**
     * 获取场景设备列表
     */
    @GetMapping("/{sceneId}/devices")
    public ApiResponse<List<SceneDevice>> getSceneDevices(@PathVariable Integer sceneId) {
        log.info("API调用: 获取场景设备列表 - 场景ID: {}", sceneId);
        try {
            // 验证场景是否存在且属于当前用户
            Scene scene = sceneService.getSceneById(sceneId);
            // 获取场景设备列表
            List<SceneDevice> devices = sceneService.getSceneDevices(sceneId);
            return ApiResponse.success(devices, "获取场景设备列表成功");
        } catch (Exception e) {
            log.error("获取场景设备列表失败: {}", e.getMessage());
            return ApiResponse.error("获取场景设备列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取设备命令列表
     */
    @GetMapping("/device/{deviceId}/commands")
    public ApiResponse<List<SceneCommand>> getDeviceCommands(@PathVariable Integer deviceId) {
        log.info("API调用: 获取设备命令列表 - 设备ID: {}", deviceId);
        try {
            // 验证设备是否存在且属于当前用户
            SceneDevice device = sceneService.getSceneDeviceById(deviceId);
            // 获取设备命令列表
            List<SceneCommand> commands = sceneService.getDeviceCommands(deviceId);
            return ApiResponse.success(commands, "获取设备命令列表成功");
        } catch (Exception e) {
            log.error("获取设备命令列表失败: {}", e.getMessage());
            return ApiResponse.error("获取设备命令列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取场景执行历史
     */
    @GetMapping("/history")
    public ApiResponse<List<Map<String, Object>>> getSceneHistory() {
        log.info("API调用: 获取场景执行历史");
        try {
            // 验证用户是否登录
            Long userIdLong = BaseContext.getCurrentId();
            if (userIdLong == null) {
                throw new IllegalStateException("未找到当前用户ID，请先登录");
            }
            
            // 模拟场景执行历史数据
            List<Map<String, Object>> history = new ArrayList<>();
            Map<String, Object> record1 = new HashMap<>();
            record1.put("id", 1);
            record1.put("sceneName", "夜间模式");
            record1.put("time", "2024-01-12 22:30");
            record1.put("status", "success");
            history.add(record1);
            
            Map<String, Object> record2 = new HashMap<>();
            record2.put("id", 2);
            record2.put("sceneName", "早晨模式");
            record2.put("time", "2024-01-12 07:00");
            record2.put("status", "success");
            history.add(record2);
            
            Map<String, Object> record3 = new HashMap<>();
            record3.put("id", 3);
            record3.put("sceneName", "观影模式");
            record3.put("time", "2024-01-11 19:45");
            record3.put("status", "success");
            history.add(record3);
            
            return ApiResponse.success(history, "获取场景执行历史成功");
        } catch (Exception e) {
            log.error("获取场景执行历史失败: {}", e.getMessage());
            return ApiResponse.error("获取场景执行历史失败: " + e.getMessage());
        }
    }

    /**
     * 删除场景
     */
    @DeleteMapping("/{sceneId}")
    public ApiResponse<String> deleteScene(@PathVariable Integer sceneId) {
        log.info("API调用: 删除场景 - 场景ID: {}", sceneId);
        try {
            // 调用服务层删除场景
            sceneService.deleteScene(sceneId);
            return ApiResponse.success(null, "场景删除成功");
        } catch (Exception e) {
            log.error("删除场景失败: {}", e.getMessage());
            return ApiResponse.error("删除场景失败: " + e.getMessage());
        }
    }

    /**
     * 删除场景命令
     */
    @DeleteMapping("/command/{commandId}")
    public ApiResponse<String> deleteSceneCommand(@PathVariable Integer commandId) {
        log.info("API调用: 删除场景命令 - 命令ID: {}", commandId);
        try {
            // 调用服务层删除场景命令
            sceneService.deleteSceneCommand(commandId);
            return ApiResponse.success(null, "命令删除成功");
        } catch (Exception e) {
            log.error("删除场景命令失败: {}", e.getMessage());
            return ApiResponse.error("删除场景命令失败: " + e.getMessage());
        }
    }

    /**
     * API响应封装类
     */
    public static class ApiResponse<T> {
        private boolean success;
        private T data;
        private String message;

        private ApiResponse(boolean success, T data, String message) {
            this.success = success;
            this.data = data;
            this.message = message;
        }

        public static <T> ApiResponse<T> success(T data, String message) {
            return new ApiResponse<>(true, data, message);
        }

        public static <T> ApiResponse<T> error(String message) {
            return new ApiResponse<>(false, null, message);
        }

        // Getters
        public boolean isSuccess() {
            return success;
        }

        public T getData() {
            return data;
        }

        public String getMessage() {
            return message;
        }
    }

}
