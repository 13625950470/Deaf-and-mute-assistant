package com.hip.langchain4jdemo.controller;

import cn.hutool.json.JSONObject;
import com.hip.langchain4jdemo.service.BaiduApiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 手势识别控制器
 */
@RestController
@RequestMapping("/gesture")
@Tag(name = "手势控制", description = "提供手势识别和控制相关操作")
public class GestureController {

    @Autowired
    private BaiduApiService baiduApiService;

    // 手势词汇表
    private static final Map<String, String> GESTURE_VOCABULARY = new HashMap<>();
    
    // 手势指令映射
    private static final Map<String, String> GESTURE_COMMANDS = new HashMap<>();
    
    static {
        // 初始化手势词汇表（24类指定手势）
        GESTURE_VOCABULARY.put("One", "数字1");
        GESTURE_VOCABULARY.put("Five", "数字5");
        GESTURE_VOCABULARY.put("Fist", "拳头");
        GESTURE_VOCABULARY.put("OK", "OK");
        GESTURE_VOCABULARY.put("Prayer", "祈祷");
        GESTURE_VOCABULARY.put("Congratulation", "作揖");
        GESTURE_VOCABULARY.put("Honour", "作别");
        GESTURE_VOCABULARY.put("Heart_single", "单手比心");
        GESTURE_VOCABULARY.put("Thumb_up", "点赞");
        GESTURE_VOCABULARY.put("Thumb_down", "Diss");
        GESTURE_VOCABULARY.put("ILY", "我爱你");
        GESTURE_VOCABULARY.put("Palm_up", "掌心向上");
        GESTURE_VOCABULARY.put("Heart_1", "双手比心1");
        GESTURE_VOCABULARY.put("Heart_2", "双手比心2");
        GESTURE_VOCABULARY.put("Heart_3", "双手比心3");
        GESTURE_VOCABULARY.put("Two", "数字2");
        GESTURE_VOCABULARY.put("Three", "数字3");
        GESTURE_VOCABULARY.put("Four", "数字4");
        GESTURE_VOCABULARY.put("Six", "数字6");
        GESTURE_VOCABULARY.put("Seven", "数字7");
        GESTURE_VOCABULARY.put("Eight", "数字8");
        GESTURE_VOCABULARY.put("Nine", "数字9");
        GESTURE_VOCABULARY.put("Rock", "Rock");
        GESTURE_VOCABULARY.put("Insult", "竖中指");
        
        // 初始化手势指令映射
        GESTURE_COMMANDS.put("Thumb_up", "开灯");
        GESTURE_COMMANDS.put("Fist", "关灯");
        GESTURE_COMMANDS.put("Three", "打开窗帘");
        GESTURE_COMMANDS.put("Honour", "关闭窗帘");
    }

    /**
     * 获取手势词汇表
     * @return 手势词汇表
     */
    @GetMapping("/vocabulary")
    public List<Map<String, String>> getVocabulary() {
        List<Map<String, String>> vocabularyList = new ArrayList<>();
        for (Map.Entry<String, String> entry : GESTURE_VOCABULARY.entrySet()) {
            Map<String, String> item = new HashMap<>();
            item.put("original", entry.getKey());
            item.put("meaning", entry.getValue());
            vocabularyList.add(item);
        }
        return vocabularyList;
    }

    /**
     * 获取手势指令配置
     * @return 手势指令配置
     */
    @GetMapping("/commands")
    public List<Map<String, String>> getCommands() {
        List<Map<String, String>> commandList = new ArrayList<>();
        for (Map.Entry<String, String> entry : GESTURE_COMMANDS.entrySet()) {
            Map<String, String> item = new HashMap<>();
            item.put("gesture", entry.getKey());
            item.put("action", entry.getValue());
            commandList.add(item);
        }
        return commandList;
    }

    /**
     * 识别手势（旧接口，保持向后兼容）
     * @param gesture 手势名称
     * @return 识别结果
     */
    @PostMapping("/recognize")
    public Map<String, String> recognizeGesture(@RequestParam String gesture) {
        Map<String, String> result = new HashMap<>();
        if (GESTURE_VOCABULARY.containsKey(gesture)) {
            result.put("success", "true");
            result.put("gesture", gesture);
            result.put("meaning", GESTURE_VOCABULARY.get(gesture));
            result.put("action", GESTURE_COMMANDS.getOrDefault(gesture, "无对应操作"));
        } else {
            result.put("success", "false");
            result.put("message", "未识别的手势");
        }
        return result;
    }

    /**
     * 配置手势指令
     * @param gesture 手势名称
     * @param action 对应操作
     * @return 配置结果
     */
    @PostMapping("/command/configure")
    public Map<String, String> configureCommand(@RequestParam String gesture, @RequestParam String action) {
        Map<String, String> result = new HashMap<>();
        if (GESTURE_VOCABULARY.containsKey(gesture)) {
            GESTURE_COMMANDS.put(gesture, action);
            result.put("success", "true");
            result.put("message", "手势指令配置成功");
        } else {
            result.put("success", "false");
            result.put("message", "无效的手势名称");
        }
        return result;
    }

    /**
     * 批量识别手势序列
     * @param gestures 手势序列
     * @return 识别结果
     */
    @PostMapping("/recognize/batch")
    public Map<String, Object> recognizeBatch(@RequestParam List<String> gestures) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, String>> recognizedGestures = new ArrayList<>();
        StringBuilder sentence = new StringBuilder();
        
        for (String gesture : gestures) {
            if (GESTURE_VOCABULARY.containsKey(gesture)) {
                Map<String, String> item = new HashMap<>();
                item.put("gesture", gesture);
                item.put("meaning", GESTURE_VOCABULARY.get(gesture));
                recognizedGestures.add(item);
                sentence.append(GESTURE_VOCABULARY.get(gesture));
            }
        }
        
        result.put("success", "true");
        result.put("gestures", recognizedGestures);
        result.put("sentence", sentence.toString());
        
        return result;
    }

    /**
     * 检测手势和人脸（新接口，支持真实图像识别）
     * @param request 请求参数
     * @return 检测结果
     */
    @PostMapping("/detect")
    public Map<String, Object> detect(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new HashMap<>();
        try {
            String image = request.get("image");
            if (image == null || image.isEmpty()) {
                result.put("success", false);
                result.put("message", "缺少必要的 image 参数");
                return result;
            }
            
            // 调用百度 API 进行识别
            JSONObject apiResult = baiduApiService.recognizeGesture(image);
            
            // 转换为前端需要的格式
            result.put("result_num", apiResult.getInt("result_num", 0));
            result.put("result", apiResult.getJSONArray("result"));
            result.put("log_id", apiResult.getLong("log_id", 0L));
            result.put("success", true);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "识别失败: " + e.getMessage());
        }
        return result;
    }
}
