## 实现方案

### 1. 数据库设计

**场景表（scene）**
- id: INT (主键)
- name: VARCHAR(50) (场景名称)
- description: VARCHAR(255) (场景描述)
- user_id: INT (用户ID)
- is_recommended: TINYINT(1) (是否推荐场景)
- status: TINYINT(1) (场景状态)
- created_at: DATETIME (创建时间)
- updated_at: DATETIME (更新时间)

**场景设备关联表（scene_device）**
- id: INT (主键)
- scene_id: INT (场景ID)
- device_mac: VARCHAR(20) (设备MAC地址)
- device_name: VARCHAR(50) (设备名称)
- device_type: VARCHAR(20) (设备类型)
- order_index: INT (执行顺序)
- created_at: DATETIME (创建时间)

**场景控制指令表（scene_command）**
- id: INT (主键)
- scene_device_id: INT (场景设备关联ID)
- command_type: VARCHAR(20) (指令类型：tts, steering, trafficlight, rgb等)
- command_value: TEXT (指令值，JSON格式)
- delay_ms: INT (执行延迟毫秒)
- created_at: DATETIME (创建时间)

### 2. 后端实现

**实体类**
- Scene.java
- SceneDevice.java
- SceneCommand.java

**Mapper接口**
- SceneMapper.java (数据库操作)
- SceneDeviceMapper.java
- SceneCommandMapper.java

**Service层**
- SceneService.java
  - getRecommendedScenes()：获取推荐场景
  - getUserScenes()：获取用户场景
  - executeScene()：执行场景（核心方法）
  - 多设备并发控制（使用CompletableFuture）
  - MQTT消息发送逻辑

**Controller层**
- SceneController.java
  - GET /api/scene/recommended：获取推荐场景
  - GET /api/scene/user：获取用户场景
  - POST /api/scene/execute/{sceneId}：执行场景

### 3. 前端实现

**API修改**
- 修改 scene.js 中的 getRecommendedScenes() 方法
- 修改 executeScene() 方法
- 连接到后端真实API
- 适配后端响应格式

**UI适配**
- 为场景添加图标映射
- 优化场景执行反馈

### 4. MQTT控制逻辑

**参考 ToolsService.java**
- 使用相同的MQTT发送格式
- 支持多设备并发控制
- 实现执行延迟和顺序控制
- 确保消息主题设置正确

### 5. 数据初始化

**推荐场景数据**
- 欢迎回家：绿色状态灯 + 白色氛围灯 + 窗帘打开
- 影院模式：蓝色氛围灯 + 窗帘关闭
- 睡眠模式：暖黄色氛围灯 + 窗帘关闭
- 阅读模式：白色氛围灯 + 窗帘半开
- 派对模式：紫色氛围灯 + 窗帘打开

## 技术要点

1. **多设备并发控制**：使用CompletableFuture实现并行执行
2. **MQTT消息格式**：保持与现有系统一致
3. **执行顺序控制**：支持设备执行顺序和延迟
4. **错误处理**：完善的异常捕获和用户提示
5. **跨域支持**：确保前后端通信正常

## 预期效果

- 前端页面显示推荐场景列表
- 点击场景执行按钮，触发后端API
- 后端并发发送多个MQTT消息控制设备
- 设备按预期执行场景动作
- 前端显示执行结果反馈