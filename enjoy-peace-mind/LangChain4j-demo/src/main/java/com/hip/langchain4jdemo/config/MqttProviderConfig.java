package com.hip.langchain4jdemo.config;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
@Slf4j
public class MqttProviderConfig {

    @Value("${spring.mqtt.username}")
    private String username;

    @Value("${spring.mqtt.password}")
    private String password;

    @Value("${spring.mqtt.url}")
    private String hostUrl;

    @Value("${spring.mqtt.client.id}")
    private String clientId;

    @Value("${spring.mqtt.default.topic}")
    private String defaultTopic;

    private MqttClient client;

    // 注入 Spring 管理的回调实例
    private final MqttProviderCallBack mqttCallback;

    // 通过构造函数注入（推荐）
    public MqttProviderConfig(MqttProviderCallBack mqttCallback) {
        this.mqttCallback = mqttCallback;
    }

    @PostConstruct
    public void init() {
        connect();
        subscribeDefault(); // 初始化时订阅默认主题
    }

    public void connect() {
        try {
            client = new MqttClient(hostUrl, clientId, new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);
            options.setUserName(username);
            options.setPassword(password.toCharArray());
            options.setConnectionTimeout(100);
            options.setKeepAliveInterval(20);
            options.setWill("willTopic", (clientId + "与服务器断开连接").getBytes(), 0, false);

            // 使用 Spring 注入的回调实例
            client.setCallback(mqttCallback);

            client.connect(options);
            log.info("MQTT 客户端连接成功: {}", clientId);
        } catch (MqttException e) {
            log.error("MQTT 连接失败", e);
        }
    }

    public void publish(int qos, boolean retained, String topic, String message) {
        if (client == null || !client.isConnected()) {
            log.warn("MQTT 客户端未连接，无法发布消息");
            return;
        }
        try {
            MqttMessage mqttMessage = new MqttMessage(message.getBytes());
            mqttMessage.setQos(qos);
            mqttMessage.setRetained(retained);
            MqttTopic mqttTopic = client.getTopic(topic);
            MqttDeliveryToken token = mqttTopic.publish(mqttMessage);
            token.waitForCompletion(3000); // 最多等待3秒
            log.debug("MQTT 消息已发布到: {}", topic);
        } catch (MqttException e) {
            log.error("MQTT 发布失败，主题: {}", topic, e);
        }
    }

    public void subscribe(String topic, int qos) {
        try {
            if (client != null && client.isConnected()) {
                client.subscribe(topic, qos);
                log.info("MQTT 订阅成功: {}", topic);
            }
        } catch (MqttException e) {
            log.error("MQTT 订阅失败: {}", topic, e);
        }
    }

    public void subscribeDefault() {
        subscribe(defaultTopic, 1);
    }
}