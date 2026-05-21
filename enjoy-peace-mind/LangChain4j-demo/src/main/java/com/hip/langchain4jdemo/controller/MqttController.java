package com.hip.langchain4jdemo.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hip.langchain4jdemo.config.MqttProviderConfig;
import com.hip.langchain4jdemo.context.BaseContext;
import com.hip.langchain4jdemo.pojo.MqttPayload;
import com.hip.langchain4jdemo.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/mqtt")
@Tag(name = "MQTT", description = "MQTT 相关接口")
public class MqttController {

    @Autowired
    private MqttProviderConfig providerClient;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // 工具类
    private Object tryParseValue(String value) {
        if (value == null || value.isEmpty()) return value;
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException ignored) {}
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ignored) {}
        return value;
    }

    @Operation(summary = "MQTT 发送消息，自动发送到当前用户绑定的设备")
    @GetMapping("/send")
    public Result sendMqtt(@RequestParam Map<String, String> allParams) {
        if (allParams.isEmpty()) {
            return Result.error("参数不能为空");
        }

        try {
            Long userId = BaseContext.getCurrentId();
            if (userId == null) {
                return Result.error("用户未认证");
            }

            //Redis获取绑定的设备 MAC
            String redisKey = "user:mac:" + userId;
            String mac = redisTemplate.opsForValue().get(redisKey);
            if (mac == null || mac.trim().isEmpty()) {
                return Result.error("当前用户未绑定设备，请先完成设备绑定");
            }
            mac = mac.trim();

            MqttPayload payload = new MqttPayload();
            for (Map.Entry<String, String> entry : allParams.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                payload.put(key, tryParseValue(value));
            }

            String topic = "esp32/reception/data/" + mac;
            String json = objectMapper.writeValueAsString(payload);
            providerClient.publish(0, false, topic, json);

            return Result.ok("消息已发送至设备：" + mac);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("发送失败：" + e.getMessage());
        }
    }
}