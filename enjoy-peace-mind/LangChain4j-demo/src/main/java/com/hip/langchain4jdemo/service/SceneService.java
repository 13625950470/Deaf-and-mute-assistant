package com.hip.langchain4jdemo.service;

import com.hip.langchain4jdemo.mapper.SceneMapper;
import com.hip.langchain4jdemo.mapper.SceneDeviceMapper;
import com.hip.langchain4jdemo.mapper.SceneCommandMapper;
import com.hip.langchain4jdemo.pojo.Scene;
import com.hip.langchain4jdemo.pojo.SceneDevice;
import com.hip.langchain4jdemo.pojo.SceneCommand;
import com.hip.langchain4jdemo.config.MqttProviderConfig;
import com.hip.langchain4jdemo.context.BaseContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.*;

/**
 * 场景服务类
 */
@Slf4j
@Service
public class SceneService {

    @Autowired
    private SceneMapper sceneMapper;

    @Autowired
    private SceneDeviceMapper sceneDeviceMapper;

    @Autowired
    private SceneCommandMapper sceneCommandMapper;

    @Autowired
    private MqttProviderConfig mqttProviderConfig;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExecutorService executorService = Executors.newCachedThreadPool();

    /**
     * 获取推荐场景列表
     */
    public List<Scene> getRecommendedScenes() {
        log.info("获取推荐场景列表");
        return sceneMapper.getRecommendedScenes();
    }

    /**
     * 获取用户场景列表
     */
    public List<Scene> getUserScenes() {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("获取用户场景列表 - 用户ID: {}", userId);
        return sceneMapper.getUserScenes(userId);
    }

    /**
     * 创建场景
     */
    @Transactional
    public Scene createScene(Scene scene) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("创建场景 - 用户ID: {}, 场景名称: {}", userId, scene.getName());

        // 设置用户ID和默认值
        scene.setUserId(userId);
        scene.setRecommended(false);
        scene.setStatus(true);

        // 保存场景
        sceneMapper.insert(scene);
        log.info("场景创建成功 - 场景ID: {}, 场景名称: {}", scene.getId(), scene.getName());
        return scene;
    }

    /**
     * 更新场景
     */
    @Transactional
    public Scene updateScene(Integer sceneId, Scene scene) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("更新场景 - 场景ID: {}, 场景名称: {}", sceneId, scene.getName());

        // 验证场景是否存在且属于当前用户
        Scene existingScene = sceneMapper.selectById(sceneId);
        if (existingScene == null) {
            throw new IllegalArgumentException("场景不存在");
        }
        // 允许修改推荐场景（userId为0）和自己的场景
        if (existingScene.getUserId() != 0 && !existingScene.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权修改此场景");
        }

        // 更新场景信息
        scene.setId(sceneId);
        scene.setUserId(userId);
        scene.setRecommended(existingScene.getRecommended());
        scene.setCreatedAt(existingScene.getCreatedAt());
        sceneMapper.updateById(scene);
        log.info("场景更新成功 - 场景ID: {}, 场景名称: {}", sceneId, scene.getName());
        return sceneMapper.selectById(sceneId);
    }

    /**
     * 切换场景状态
     */
    @Transactional
    public Scene toggleSceneStatus(Integer sceneId) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("切换场景状态 - 场景ID: {}", sceneId);

        // 验证场景是否存在且属于当前用户
        Scene scene = sceneMapper.selectById(sceneId);
        if (scene == null) {
            throw new IllegalArgumentException("场景不存在");
        }
        // 允许修改推荐场景（userId为0）和自己的场景
        if (scene.getUserId() != 0 && !scene.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权修改此场景");
        }

        // 切换状态
        scene.setStatus(!scene.getStatus());
        sceneMapper.updateById(scene);
        log.info("场景状态切换成功 - 场景ID: {}, 新状态: {}", sceneId, scene.getStatus());
        return scene;
    }

    /**
     * 添加场景设备
     */
    @Transactional
    public SceneDevice addSceneDevice(SceneDevice sceneDevice) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("添加场景设备 - 场景ID: {}, 设备MAC: {}", sceneDevice.getSceneId(), sceneDevice.getDeviceMac());

        // 验证场景是否存在且属于当前用户
        Scene scene = sceneMapper.selectById(sceneDevice.getSceneId());
        if (scene == null) {
            throw new IllegalArgumentException("场景不存在");
        }
        // 允许修改推荐场景（userId为0）和自己的场景
        if (scene.getUserId() != 0 && !scene.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权修改此场景");
        }

        // 保存场景设备关联
        sceneDeviceMapper.insert(sceneDevice);
        log.info("场景设备添加成功 - 关联ID: {}, 场景ID: {}, 设备MAC: {}", sceneDevice.getId(), sceneDevice.getSceneId(), sceneDevice.getDeviceMac());
        return sceneDevice;
    }

    /**
     * 添加场景命令
     */
    @Transactional
    public SceneCommand addSceneCommand(SceneCommand sceneCommand) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("添加场景命令 - 场景设备ID: {}, 命令类型: {}", sceneCommand.getSceneDeviceId(), sceneCommand.getCommandType());

        // 验证场景设备关联是否存在
        SceneDevice sceneDevice = sceneDeviceMapper.selectById(sceneCommand.getSceneDeviceId());
        if (sceneDevice == null) {
            throw new IllegalArgumentException("场景设备关联不存在");
        }

        // 验证场景是否属于当前用户
        Scene scene = sceneMapper.selectById(sceneDevice.getSceneId());
        if (scene == null) {
            throw new IllegalArgumentException("场景不存在");
        }
        // 允许修改推荐场景（userId为0）和自己的场景
        if (scene.getUserId() != 0 && !scene.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权修改此场景");
        }

        // 保存场景命令
        sceneCommandMapper.insert(sceneCommand);
        log.info("场景命令添加成功 - 命令ID: {}, 命令类型: {}", sceneCommand.getId(), sceneCommand.getCommandType());
        return sceneCommand;
    }

    /**
     * 执行场景
     */
    @Transactional
    public String executeScene(Integer sceneId) {
        log.info("执行场景 - 场景ID: {}", sceneId);

        // 验证场景是否存在
        Scene scene = sceneMapper.selectById(sceneId);
        if (scene == null || !scene.getStatus()) {
            return "场景不存在或已禁用";
        }

        // 获取场景关联的设备列表
        List<SceneDevice> devices = sceneDeviceMapper.getDevicesBySceneId(sceneId);
        log.info("获取场景设备列表 - 数量: {}", devices.size());
        if (devices.isEmpty()) {
            return "场景未关联任何设备";
        }

        // 执行每个设备的指令
        log.info("开始执行设备指令");
        CompletableFuture<Void>[] futures = devices.stream()
                .map(this::executeDeviceCommands)
                .toArray(CompletableFuture[]::new);

        // 等待所有设备指令执行完成
        try {
            CompletableFuture.allOf(futures).join();
        } catch (Exception e) {
            log.error("场景执行异常: {}", e.getMessage());
            return "场景执行过程中出现异常: " + e.getMessage();
        }

        log.info("场景执行完成 - 场景ID: {}", sceneId);
        return "场景执行成功: " + scene.getName();
    }

    /**
     * 执行设备指令
     */
    private CompletableFuture<Void> executeDeviceCommands(SceneDevice device) {
        return CompletableFuture.runAsync(() -> {
            try {
                // 获取设备的指令列表
                List<SceneCommand> commands = sceneCommandMapper.getCommandsBySceneDeviceId(device.getId());
                log.info("执行设备指令 - 设备MAC: {}, 命令数量: {}", device.getDeviceMac(), commands.size());
                
                for (SceneCommand command : commands) {
                    // 执行延迟
                    if (command.getDelayMs() > 0) {
                        Thread.sleep(command.getDelayMs());
                    }

                    // 执行指令
                    log.info("执行命令 - 类型: {}, 值: {}", command.getCommandType(), command.getCommandValue());
                    executeCommand(device.getDeviceMac(), command);
                }
            } catch (Exception e) {
                log.error("执行设备指令异常 - 设备MAC: {}, 错误: {}", device.getDeviceMac(), e.getMessage());
                throw new CompletionException(e);
            }
        }, executorService);
    }

    /**
     * 执行单个指令
     */
    private void executeCommand(String deviceMac, SceneCommand command) throws Exception {
        String commandType = command.getCommandType();
        String commandValue = command.getCommandValue();

        // 解析指令值
        JsonNode rootNode = objectMapper.readTree(commandValue);
        String value = rootNode.get("value").asText();

        // 构建MQTT消息
        String payload = buildMqttPayload(commandType, value);
        String topic = "esp32/reception/data/" + deviceMac;

        // 发送MQTT消息
        mqttProviderConfig.publish(0, false, topic, payload);
        log.info("发送MQTT指令 - 设备MAC: {}, 类型: {}, 内容: {}", deviceMac, commandType, payload);
    }

    /**
     * 构建MQTT消息负载
     */
    private String buildMqttPayload(String commandType, String value) {
        switch (commandType) {
            case "tts":
                return "{\"tts\":\"" + value + "\"}";
            case "steering":
                return "{\"steering\":" + value + "}";
            case "trafficlight":
                return "{\"trafficlight\":\"" + value + "\"}";
            case "rgb":
                return "{\"rgb\":\"" + value + "\"}";
            default:
                throw new IllegalArgumentException("不支持的指令类型: " + commandType);
        }
    }

    /**
     * 关闭线程池
     */
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 获取场景详情
     */
    public Scene getSceneById(Integer sceneId) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("获取场景详情 - 场景ID: {}, 用户ID: {}", sceneId, userId);

        // 验证场景是否存在且属于当前用户
        Scene scene = sceneMapper.selectById(sceneId);
        if (scene == null) {
            throw new IllegalArgumentException("场景不存在");
        }
        // 允许访问推荐场景（userId为0）和自己的场景
        if (scene.getUserId() != 0 && !scene.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权访问此场景");
        }

        return scene;
    }

    /**
     * 获取场景设备列表
     */
    public List<SceneDevice> getSceneDevices(Integer sceneId) {
        // 验证场景是否存在且属于当前用户
        getSceneById(sceneId);
        
        log.info("获取场景设备列表 - 场景ID: {}", sceneId);
        return sceneDeviceMapper.getDevicesBySceneId(sceneId);
    }

    /**
     * 获取场景设备详情
     */
    public SceneDevice getSceneDeviceById(Integer deviceId) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("获取场景设备详情 - 设备ID: {}, 用户ID: {}", deviceId, userId);

        // 验证场景设备关联是否存在
        SceneDevice sceneDevice = sceneDeviceMapper.selectById(deviceId);
        if (sceneDevice == null) {
            throw new IllegalArgumentException("场景设备关联不存在");
        }

        // 验证场景是否属于当前用户
        Scene scene = sceneMapper.selectById(sceneDevice.getSceneId());
        if (scene == null) {
            throw new IllegalArgumentException("场景不存在");
        }
        // 允许访问推荐场景（userId为0）和自己的场景
        if (scene.getUserId() != 0 && !scene.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权访问此设备");
        }

        return sceneDevice;
    }

    /**
     * 获取设备命令列表
     */
    public List<SceneCommand> getDeviceCommands(Integer deviceId) {
        // 验证设备是否存在且属于当前用户
        getSceneDeviceById(deviceId);
        
        log.info("获取设备命令列表 - 设备ID: {}", deviceId);
        return sceneCommandMapper.getCommandsBySceneDeviceId(deviceId);
    }

    /**
     * 删除场景
     */
    @Transactional
    public void deleteScene(Integer sceneId) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("删除场景 - 场景ID: {}, 用户ID: {}", sceneId, userId);

        // 验证场景是否存在且属于当前用户
        Scene scene = getSceneById(sceneId);

        // 获取场景关联的设备列表
        List<SceneDevice> devices = sceneDeviceMapper.getDevicesBySceneId(sceneId);
        log.info("删除场景设备关联 - 数量: {}", devices.size());

        // 先删除每个设备关联的命令
        for (SceneDevice device : devices) {
            List<SceneCommand> commands = sceneCommandMapper.getCommandsBySceneDeviceId(device.getId());
            log.info("删除设备命令 - 设备ID: {}, 命令数量: {}", device.getId(), commands.size());
            for (SceneCommand command : commands) {
                sceneCommandMapper.deleteById(command.getId());
            }
            // 再删除设备关联
            sceneDeviceMapper.deleteById(device.getId());
        }

        // 最后删除场景
        sceneMapper.deleteById(sceneId);
        log.info("场景删除成功 - 场景ID: {}", sceneId);
    }

    /**
     * 删除场景命令
     */
    @Transactional
    public void deleteSceneCommand(Integer commandId) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("删除场景命令 - 命令ID: {}, 用户ID: {}", commandId, userId);

        // 获取命令信息
        SceneCommand command = sceneCommandMapper.selectById(commandId);
        if (command == null) {
            throw new IllegalArgumentException("命令不存在");
        }

        // 验证设备是否存在且属于当前用户
        SceneDevice device = getSceneDeviceById(command.getSceneDeviceId());

        // 删除命令
        sceneCommandMapper.deleteById(commandId);
        log.info("场景命令删除成功 - 命令ID: {}", commandId);
    }

}
