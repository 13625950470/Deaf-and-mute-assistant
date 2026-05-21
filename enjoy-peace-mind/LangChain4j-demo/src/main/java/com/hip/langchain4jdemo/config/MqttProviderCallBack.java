package com.hip.langchain4jdemo.config;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hip.langchain4jdemo.pojo.Data;
import com.hip.langchain4jdemo.service.DataService;
import com.hip.langchain4jdemo.utils.TimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;


/**
 * MQTT 消息回调处理器
 */
@Component
@Slf4j
public class MqttProviderCallBack implements MqttCallback {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DataService dataService;
    /**
     * 连接丢失回调
     */
    @Override
    public void connectionLost(Throwable cause) {
        log.warn("MQTT 连接断开", cause);
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws JsonProcessingException {
        String payload = new String(message.getPayload());
        log.info("MQTT主题: {}， 消息: {}", topic, payload);
        TimeUtil timeUtil = new TimeUtil();
        if (topic != null && topic.startsWith("esp32/reception/response/")) {
            var jsonNode = objectMapper.readTree(payload);
            ((ObjectNode) jsonNode).remove("utcdate");

            Data data = objectMapper.treeToValue(jsonNode, Data.class);

            // 设置服务器当前时间
            data.setUtcdate(LocalDateTimeUtil.now());
            data.setUtcdate(LocalDateTimeUtil.now());
            log.info("解析到数据: temperature={}, humidity={}", data.getTemperature(), data.getHumidity());
            dataService.save(data);
        }
    }

    /**
     * 消息发布完成回调（仅对 QoS > 0 有效）
     */
    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // 通常用于确认消息是否成功送达（发布端）
        if (token.isComplete()) {
            log.debug("MQTT 消息已成功发布");
        }
    }
}