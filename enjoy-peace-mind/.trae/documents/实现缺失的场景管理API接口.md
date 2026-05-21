# 实现缺失的场景管理API接口

## 问题分析

根据前端错误信息，后端缺少以下API接口：
- `GET /api/scene/{sceneId}` - 获取场景详情
- `GET /api/scene/{sceneId}/devices` - 获取场景设备列表
- `GET /api/scene/device/{deviceId}/commands` - 获取设备命令列表

同时还存在CORS跨域问题需要解决。

## 解决方案

### 1. 在SceneController中添加缺失的API接口

#### 1.1 添加获取场景详情接口
- 实现 `GET /api/scene/{sceneId}` 接口
- 使用 `sceneMapper.selectById(sceneId)` 获取场景详情
- 添加权限验证，确保用户只能访问自己的场景

#### 1.2 添加获取场景设备列表接口
- 实现 `GET /api/scene/{sceneId}/devices` 接口
- 使用 `sceneDeviceMapper.getDevicesBySceneId(sceneId)` 获取设备列表
- 添加权限验证，确保用户只能访问自己场景的设备

#### 1.3 添加获取设备命令列表接口
- 实现 `GET /api/scene/device/{deviceId}/commands` 接口
- 使用 `sceneCommandMapper.getCommandsBySceneDeviceId(deviceId)` 获取命令列表
- 添加权限验证，确保用户只能访问自己场景的命令

### 2. 优化CORS配置

- 确保 `@CrossOrigin` 注解正确配置
- 处理 OPTIONS 预检请求
- 确保所有API接口都能正确处理跨域请求

### 3. 测试验证

- 测试所有新增的API接口是否正常工作
- 测试前端是否能正常调用这些接口
- 验证数据是否正确保存到数据库
- 测试CORS跨域问题是否解决

## 技术实现

- 使用现有的 `SceneService` 中的方法实现业务逻辑
- 遵循现有的API响应格式和错误处理机制
- 确保所有接口都添加了适当的日志记录
- 保持代码风格与现有代码一致

## 预期结果

- 前端能够正常获取场景详情、设备列表和命令列表
- 所有API接口都能正确响应并返回数据
- 数据能够正确保存到数据库并从数据库读取
- CORS跨域问题得到解决
- 前端不再使用模拟数据，而是使用真实的后端数据