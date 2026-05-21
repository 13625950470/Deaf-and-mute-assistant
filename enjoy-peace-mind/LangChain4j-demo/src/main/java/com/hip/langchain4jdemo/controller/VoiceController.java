package com.hip.langchain4jdemo.controller;

import com.hip.langchain4jdemo.utils.Result;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/voice")
public class VoiceController {

    private final List<Map<String, Object>> voiceCommands = new ArrayList<>();
    private final List<Map<String, Object>> voiceHistory = new ArrayList<>();
    private final AtomicInteger historyIdCounter = new AtomicInteger(1);

    public VoiceController() {
        // 初始化默认语音命令
        initDefaultVoiceCommands();
    }

    private void initDefaultVoiceCommands() {
        addVoiceCommand("控制灯光", "💡", List.of("打开灯光", "关闭灯光", "调亮灯光", "调暗灯光"));
        addVoiceCommand("控制窗帘", "窗帘", List.of("打开窗帘", "关闭窗帘"));
        addVoiceCommand("执行场景", "🎬", List.of("执行夜间模式", "执行早晨模式"));
        addVoiceCommand("查询环境", "🌡️", List.of("当前温度是多少", "现在湿度是多少"));
        addVoiceCommand("控制设备", "📱", List.of("打开电视", "关闭空调", "设置温度"));
        addVoiceCommand("系统操作", "⚙️", List.of("静音", "取消静音", "重启系统"));
    }

    private void addVoiceCommand(String name, String icon, List<String> examples) {
        Map<String, Object> command = new HashMap<>();
        command.put("id", voiceCommands.size() + 1);
        command.put("name", name);
        command.put("icon", icon);
        command.put("examples", examples);
        voiceCommands.add(command);
    }

    // 获取语音命令列表
    @GetMapping("/commands")
    public Result<List<Map<String, Object>>> getVoiceCommands() {
        return Result.ok(voiceCommands);
    }

    // 识别语音命令
    @PostMapping("/recognize")
    public Result<Map<String, Object>> recognizeVoice(@RequestBody Map<String, String> voiceData) {
        String audioData = voiceData.get("audioData");
        String language = voiceData.getOrDefault("language", "zh-CN");

        // 模拟语音识别过程
        Map<String, Object> recognitionResult = new HashMap<>();
        recognitionResult.put("recognizedText", simulateVoiceRecognition(audioData));
        recognitionResult.put("confidence", 0.95);
        recognitionResult.put("language", language);

        // 解析命令并生成响应
        Map<String, Object> commandResult = parseVoiceCommand(recognitionResult.get("recognizedText").toString());
        recognitionResult.put("commandResult", commandResult);

        // 记录语音命令历史
        addHistoryRecord(recognitionResult.get("recognizedText").toString(), commandResult.get("status").toString());

        return Result.ok(recognitionResult);
    }

    private String simulateVoiceRecognition(String audioData) {
        // 模拟语音识别结果
        List<String> possibleCommands = new ArrayList<>();
        possibleCommands.add("打开灯光");
        possibleCommands.add("关闭窗帘");
        possibleCommands.add("执行夜间模式");
        possibleCommands.add("当前温度是多少");
        possibleCommands.add("打开电视");
        possibleCommands.add("设置温度为26度");

        if (audioData != null && !audioData.isEmpty()) {
            // 这里可以根据audioData的内容进行更智能的模拟
        }

        int randomIndex = (int) (Math.random() * possibleCommands.size());
        return possibleCommands.get(randomIndex);
    }

    private Map<String, Object> parseVoiceCommand(String commandText) {
        Map<String, Object> result = new HashMap<>();

        // 简单的命令解析逻辑
        if (commandText.contains("打开灯光") || commandText.contains("开灯")) {
            result.put("type", "device_control");
            result.put("device", "rgbLight");
            result.put("action", "turnOn");
            result.put("status", "success");
            result.put("response", "已打开灯光");
        } else if (commandText.contains("关闭灯光") || commandText.contains("关灯")) {
            result.put("type", "device_control");
            result.put("device", "rgbLight");
            result.put("action", "turnOff");
            result.put("status", "success");
            result.put("response", "已关闭灯光");
        } else if (commandText.contains("打开窗帘")) {
            result.put("type", "device_control");
            result.put("device", "curtain");
            result.put("action", "open");
            result.put("status", "success");
            result.put("response", "已打开窗帘");
        } else if (commandText.contains("关闭窗帘")) {
            result.put("type", "device_control");
            result.put("device", "curtain");
            result.put("action", "close");
            result.put("status", "success");
            result.put("response", "已关闭窗帘");
        } else if (commandText.contains("夜间模式")) {
            result.put("type", "scene_execution");
            result.put("scene", "夜间模式");
            result.put("status", "success");
            result.put("response", "已执行夜间模式");
        } else if (commandText.contains("早晨模式")) {
            result.put("type", "scene_execution");
            result.put("scene", "早晨模式");
            result.put("status", "success");
            result.put("response", "已执行早晨模式");
        } else if (commandText.contains("温度")) {
            result.put("type", "environment_query");
            result.put("query", "temperature");
            result.put("status", "success");
            result.put("response", "当前温度是25度");
        } else if (commandText.contains("湿度")) {
            result.put("type", "environment_query");
            result.put("query", "humidity");
            result.put("status", "success");
            result.put("response", "当前湿度是60%");
        } else {
            result.put("type", "unknown");
            result.put("status", "error");
            result.put("response", "抱歉，我没有理解您的命令");
        }

        return result;
    }

    private void addHistoryRecord(String command, String status) {
        Map<String, Object> history = new HashMap<>();
        history.put("id", historyIdCounter.getAndIncrement());
        history.put("command", command);
        history.put("status", status);
        history.put("time", getCurrentTime());
        voiceHistory.add(history);

        // 限制历史记录数量
        if (voiceHistory.size() > 100) {
            voiceHistory.remove(0);
        }
    }

    private String getCurrentTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(new java.util.Date());
    }

    // 获取语音命令历史
    @GetMapping("/history")
    public Result<List<Map<String, Object>>> getVoiceHistory() {
        return Result.ok(voiceHistory);
    }

    // 清空语音命令历史
    @DeleteMapping("/history")
    public Result<Void> clearVoiceHistory() {
        voiceHistory.clear();
        historyIdCounter.set(1);
        return Result.ok(null);
    }

    // 获取语音设置
    @GetMapping("/settings")
    public Result<Map<String, Object>> getVoiceSettings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("recognitionEngine", "百度AI");
        settings.put("wakeWord", "你好，智能家居");
        settings.put("voiceFeedback", true);
        settings.put("voiceSpeed", 1.0);
        settings.put("language", "zh-CN");
        settings.put("sensitivity", 0.8);
        return Result.ok(settings);
    }

    // 更新语音设置
    @PutMapping("/settings")
    public Result<Map<String, Object>> updateVoiceSettings(@RequestBody Map<String, Object> settingsData) {
        // 模拟更新设置
        Map<String, Object> updatedSettings = new HashMap<>();
        updatedSettings.put("recognitionEngine", settingsData.getOrDefault("recognitionEngine", "百度AI"));
        updatedSettings.put("wakeWord", settingsData.getOrDefault("wakeWord", "你好，智能家居"));
        updatedSettings.put("voiceFeedback", settingsData.getOrDefault("voiceFeedback", true));
        updatedSettings.put("voiceSpeed", settingsData.getOrDefault("voiceSpeed", 1.0));
        updatedSettings.put("language", settingsData.getOrDefault("language", "zh-CN"));
        updatedSettings.put("sensitivity", settingsData.getOrDefault("sensitivity", 0.8));

        return Result.ok(updatedSettings);
    }

    // 语音训练状态
    @GetMapping("/training/status")
    public Result<Map<String, Object>> getTrainingStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("trainingEnabled", true);
        status.put("trainingProgress", 0);
        status.put("lastTrainingDate", getCurrentTime());
        status.put("recommendation", "建议定期进行语音训练以提高识别准确率");
        return Result.ok(status);
    }

    // 开始语音训练
    @PostMapping("/training/start")
    public Result<Map<String, Object>> startTraining() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "started");
        result.put("message", "语音训练已开始，请按照提示进行操作");
        result.put("estimatedTime", "约3分钟");
        return Result.ok(result);
    }

    // 停止语音训练
    @PostMapping("/training/stop")
    public Result<Map<String, Object>> stopTraining() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "stopped");
        result.put("message", "语音训练已停止");
        return Result.ok(result);
    }

    // 语音合成
    @PostMapping("/synthesize")
    public Result<Map<String, Object>> synthesizeSpeech(@RequestBody Map<String, Object> synthesisData) {
        String text = (String) synthesisData.get("text");
        String voice = (String) synthesisData.getOrDefault("voice", "default");
        double speed = (double) synthesisData.getOrDefault("speed", 1.0);

        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "语音合成成功");
        result.put("audioUrl", "/api/voice/audio/synthesized" + System.currentTimeMillis() + ".mp3");
        result.put("text", text);
        result.put("voice", voice);
        result.put("speed", speed);

        return Result.ok(result);
    }
}
