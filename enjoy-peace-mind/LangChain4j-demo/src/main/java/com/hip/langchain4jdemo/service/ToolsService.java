package com.hip.langchain4jdemo.service;

import com.hip.langchain4jdemo.config.MqttProviderConfig;
import com.hip.langchain4jdemo.context.BaseContext;
import com.hip.langchain4jdemo.pojo.Data;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * AI智能家居控制工具类 - 单设备版本（支持多用户）
 * 针对当前登录用户的绑定设备提供完整的智能控制功能
 */
@Service
public class ToolsService {

    private static final Logger logger = LoggerFactory.getLogger(ToolsService.class);

    //redis的key：user:mac:userId
    private static final String USER_DEVICE_MAC_KEY_PREFIX = "user:mac:";

    @Autowired
    private MqttProviderConfig providerClient;

    @Autowired
    private DataService dataService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // 颜色映射表
    private static final Map<String, int[]> COLOR_MAP = new HashMap<>();
    static {
        COLOR_MAP.put("red", new int[]{255, 0, 0});
        COLOR_MAP.put("green", new int[]{0, 255, 0});
        COLOR_MAP.put("blue", new int[]{0, 0, 255});
        COLOR_MAP.put("white", new int[]{255, 255, 255});
        COLOR_MAP.put("yellow", new int[]{255, 255, 0});
        COLOR_MAP.put("purple", new int[]{128, 0, 128});
        COLOR_MAP.put("orange", new int[]{255, 165, 0});
        COLOR_MAP.put("pink", new int[]{255, 192, 203});
        COLOR_MAP.put("cyan", new int[]{0, 255, 255});
        COLOR_MAP.put("warmwhite", new int[]{255, 180, 107});
        COLOR_MAP.put("coolwhite", new int[]{235, 245, 255});
    }

    /**
     * 获取当前登录用户绑定的设备 MAC 地址
     */
    private String getCurrentUserDeviceMac() {
        Long userId = BaseContext.getCurrentId();
        if (userId == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        String key = USER_DEVICE_MAC_KEY_PREFIX + userId;
        String mac = redisTemplate.opsForValue().get(key);
        if (mac == null || mac.trim().isEmpty()) {
            throw new IllegalStateException("当前用户未绑定智能设备，请先在个人设置中绑定设备MAC地址");
        }
        return mac.trim();
    }

    /**
     * 构建设备数据主题
     */
    private String buildDeviceDataTopic(String mac) {
        return "esp32/reception/data/" + mac;
    }

    /**
     * 查询当前环境数据（温湿度和亮度）
     */
    @Tool("查询当前环境数据：获取最新的温度、湿度和亮度传感器读数，用于环境监测和智能调节。")
    public String queryEnvironmentData() {
        try {
            String mac = getCurrentUserDeviceMac();
            Data latestData = dataService.getOne(new LambdaQueryWrapper<Data>()
                    .eq(Data::getMacaddress, mac)
                    .orderByDesc(Data::getId)
                    .last("LIMIT 1"));

            if (latestData == null) {
                return "暂时无法获取环境数据，请检查设备连接状态";
            }

            String temperature = latestData.getTemperature() != null ? latestData.getTemperature().toString() : "未知";
            String humidity = latestData.getHumidity() != null ? latestData.getHumidity().toString() : "未知";
            String luminance = latestData.getLuminance() != null ? latestData.getLuminance().toString() : "未知";

            // 环境状态评估
            String tempStatus = evaluateTemperature(latestData.getTemperature());
            String humidityStatus = evaluateHumidity(latestData.getHumidity());
            String lightStatus = evaluateLuminance(latestData.getLuminance());

            StringBuilder result = new StringBuilder();
            result.append("当前环境监测数据：\n");
            result.append("🌡️ 温度: ").append(temperature).append("°C - ").append(tempStatus).append("\n");
            result.append("💧 湿度: ").append(humidity).append("% - ").append(humidityStatus).append("\n");
            result.append("💡 亮度: ").append(luminance).append("lux - ").append(lightStatus).append("\n");

            // 智能建议
            result.append("\n智能建议：\n");
            result.append(generateEnvironmentSuggestions(latestData));

            logger.info("查询环境数据 - 用户ID: {}, MAC: {}, 温度: {}, 湿度: {}, 亮度: {}",
                    BaseContext.getCurrentId(), mac, temperature, humidity, luminance);
            return result.toString();

        } catch (Exception e) {
            logger.error("查询环境数据失败: {}", e.getMessage());
            return "查询环境数据时出现错误: " + e.getMessage();
        }
    }

    /**
     * 环境数据欢迎播报
     */
    @Tool("环境欢迎播报：获取当前环境数据并用友好的语音方式进行播报，适合欢迎场景。")
    public String welcomeWithEnvironment() {
        try {
            String mac = getCurrentUserDeviceMac();
            Data latestData = dataService.getOne(new LambdaQueryWrapper<Data>()
                    .eq(Data::getMacaddress, mac)
                    .orderByDesc(Data::getId)
                    .last("LIMIT 1"));

            if (latestData == null) {
                return "暂时无法获取环境数据";
            }

            String temperature = latestData.getTemperature() != null ? latestData.getTemperature().toString() : "未知";
            String humidity = latestData.getHumidity() != null ? latestData.getHumidity().toString() : "未知";

            String welcomeMessage = String.format("欢迎回家！当前室内温度%s度，湿度百分之%s，环境舒适。",
                    temperature, humidity);

            // 发送语音播报
            String payload = String.format("{\"tts\":\"%s\"}", welcomeMessage);
            sendMqttMessage(payload);

            logger.info("环境欢迎播报 - 用户ID: {}, 内容: {}", BaseContext.getCurrentId(), welcomeMessage);
            return "已播报环境欢迎信息: " + welcomeMessage;

        } catch (Exception e) {
            logger.error("环境欢迎播报失败: {}", e.getMessage());
            return "环境欢迎播报失败: " + e.getMessage();
        }
    }

    /**
     * 根据环境数据自动调节设备
     */
    @Tool("智能环境调节：根据当前温度、湿度和亮度自动调节灯光、窗帘等设备，创造舒适环境。")
    public String autoAdjustByEnvironment() {
        try {
            String mac = getCurrentUserDeviceMac();
            Data latestData = dataService.getOne(new LambdaQueryWrapper<Data>()
                    .eq(Data::getMacaddress, mac)
                    .orderByDesc(Data::getId)
                    .last("LIMIT 1"));

            if (latestData == null) {
                return "无法获取环境数据，自动调节失败";
            }

            StringBuilder actions = new StringBuilder();
            actions.append("智能环境调节结果：\n");

            // 根据亮度调节灯光
            if (latestData.getLuminance() != null) {
                if (latestData.getLuminance().compareTo(new BigDecimal("100")) < 0) { // 环境太暗
                    setAmbientLightColor("warmwhite");
                    actions.append("💡 环境较暗，已开启暖白色灯光\n");
                } else if (latestData.getLuminance().compareTo(new BigDecimal("500")) > 0) { // 环境太亮
                    setCurtainPosition(90); // 半关窗帘
                    actions.append("☀️ 环境较亮，已半关窗帘\n");
                }
            }

            // 根据温度调节氛围
            if (latestData.getTemperature() != null) {
                if (latestData.getTemperature().compareTo(new BigDecimal("28")) > 0) { // 温度偏高
                    setAmbientLightColor("blue");
                    actions.append("🔥 温度偏高，已切换蓝色清凉氛围\n");
                } else if (latestData.getTemperature().compareTo(new BigDecimal("18")) < 0) { // 温度偏低
                    setAmbientLightColor("orange");
                    actions.append("❄️ 温度偏低，已切换橙色温暖氛围\n");
                }
            }

            // 根据湿度给出建议
            if (latestData.getHumidity() != null) {
                if (latestData.getHumidity().compareTo(new BigDecimal("80")) > 0) {
                    actions.append("💦 湿度较高，建议开启除湿模式\n");
                } else if (latestData.getHumidity().compareTo(new BigDecimal("30")) < 0) {
                    actions.append("🏜️ 湿度较低，建议使用加湿器\n");
                }
            }

            if (actions.toString().equals("智能环境调节结果：\n")) {
                actions.append("✅ 当前环境舒适，无需调节");
            }

            logger.info("智能环境调节完成 - 用户ID: {}", BaseContext.getCurrentId());
            return actions.toString();

        } catch (Exception e) {
            logger.error("智能环境调节失败: {}", e.getMessage());
            return "智能环境调节失败: " + e.getMessage();
        }
    }

    /**
     * 开启红色警示灯
     */
    @Tool("开启红色警示灯：用于紧急情况、警报或重要提醒。若仅需红灯，则亮红灯；若需红黄警告，则红灯和黄灯同时亮。绿灯始终不亮。离开家庭off表示全部关闭")
    public String turnOnRedWarningLight(
            @P("模式：'red_only' 表示仅红灯亮，'red_and_yellow' 表示红灯和黄灯同时亮,off表示全部关闭") String mode
    ) {
        String state;
        switch (mode.toLowerCase()) {
            case "red_only":
                state = "1,0,0";
                break;
            case "red_and_yellow":
                state = "1,1,0";
                break;
            case "off":
                state = "0,0,0";
                break;
            default:
                return "错误：仅支持 'red_only' 或 'red_and_yellow' 模式";
        }
        String payload = "{\"trafficlight\":\"" + state + "\"}";
        logger.info("开启警示灯 - 用户ID: {}, 模式: {}", BaseContext.getCurrentId(), mode);
        return sendMqttMessage(payload);
    }

    /**
     * 设置氛围灯颜色
     */
    @Tool("设置氛围灯颜色：根据用户要求开启对应颜色的RGB灯光，用于营造不同的氛围场景。")
    public String setAmbientLightColor(
            @P("颜色名称，如 red, green, blue, white, yellow, purple, orange, pink, cyan, warmwhite, coolwhite 等") String colorName
    ) {
        String normalized = colorName.toLowerCase().trim();

        int[] rgb = COLOR_MAP.get(normalized);
        if (rgb == null) {
            return "错误：暂不支持 '" + colorName + "' 颜色，请使用: " + String.join(", ", COLOR_MAP.keySet());
        }

        String payload = String.format("{\"rgb\":\"%d,%d,%d\"}", rgb[0], rgb[1], rgb[2]);
        logger.info("设置氛围灯颜色 - 用户ID: {}, 颜色: {}", BaseContext.getCurrentId(), colorName);
        return sendMqttMessage(payload);
    }

    /**
     * 设置智能窗帘位置（舵机角度）
     */
    @Tool("设置窗帘开合程度：控制窗帘的开合状态，0度表示完全关闭（遮光），180度表示完全打开（透光）。")
    public String setCurtainPosition(
            @P("舵机角度，整数，范围 0 到 180。0 表示窗帘完全关闭，180 表示完全打开") int angle
    ) {
        if (angle < 0 || angle > 180) {
            return "错误：角度必须在 0 到 180 之间";
        }

        String payload = String.format("{\"steering\":%d}", angle);
        logger.info("设置窗帘位置 - 用户ID: {}, 角度: {}", BaseContext.getCurrentId(), angle);
        return sendMqttMessage(payload);
    }

    /**
     * 开启绿色状态灯
     */
    @Tool("开启绿色状态灯：绿灯亮起，表示系统运行正常、环境准备就绪或安全状态确认。")
    public String turnOnGreenLight() {
        String payload = "{\"trafficlight\":\"0,0,1\"}";
        logger.info("开启绿色状态灯 - 用户ID: {}", BaseContext.getCurrentId());
        return sendMqttMessage(payload);
    }

    /**
     * 开启黄色状态灯
     */
    @Tool("开启黄色状态灯：黄灯亮起，表示等待、准备中或需要注意的状态。")
    public String turnOnYellowLight() {
        String payload = "{\"trafficlight\":\"0,1,0\"}";
        logger.info("开启黄色状态灯 - 用户ID: {}", BaseContext.getCurrentId());
        return sendMqttMessage(payload);
    }

    /**
     * 离开家庭关闭状态灯
     */
    @Tool("离开家庭关闭状态灯")
    public String offLight() {
        String payload = "{\"trafficlight\":\"0,0,0\"}";
        logger.info("关闭状态灯 - 用户ID: {}", BaseContext.getCurrentId());
        return sendMqttMessage(payload);
    }

    /**
     * 关闭所有灯光
     */
    @Tool("关闭所有灯光：包括警示灯、氛围灯和状态灯，让设备进入休息状态。")
    public String turnOffAllLights() {
        String rgbPayload = "{\"rgb\":\"0,0,0\"}";
        String trafficLightPayload = "{\"trafficlight\":\"1,1,1\"}";

        sendMqttMessage(rgbPayload);
        String result = sendMqttMessage(trafficLightPayload);

        logger.info("关闭所有灯光 - 用户ID: {}", BaseContext.getCurrentId());
        return "已关闭所有灯光";
    }

    /**
     * 语音播报一段中文内容
     */
    @Tool("语音播报一段中文提示，用于欢迎、提醒、庆祝等场景，播放温馨语句或重要通知。")
    public String speakText(
            @P("要播报的中文内容，建议简洁明了，不超过30字") String text
    ) {
        if (text == null || text.trim().isEmpty()) {
            return "错误：播报内容不能为空";
        }
        if (text.length() > 30) {
            return "错误：播报内容过长，请控制在30字以内";
        }

        String payload = String.format("{\"tts\":\"%s\"}", text.trim());
        logger.info("语音播报 - 用户ID: {}, 内容: {}", BaseContext.getCurrentId(), text);
        return sendMqttMessage(payload);
    }

    /**
     * 设置场景模式
     */
    @Tool("设置智能家居场景模式：一键设置多个设备状态，快速切换到预定义场景。")
    public String setSceneMode(
            @P("场景模式：'welcome'-欢迎模式, 'movie'-影院模式, 'sleep'-睡眠模式, 'reading'-阅读模式, 'party'-派对模式, 'off'-关闭所有") String scene
    ) {
        String result;

        switch (scene.toLowerCase()) {
            case "welcome":
                turnOnGreenLight();
                setAmbientLightColor("white");
                setCurtainPosition(180);
                result = "已设置欢迎模式：绿色状态灯亮起，白色氛围灯，窗帘打开";
                break;

            case "movie":
                turnOffAllLights();
                setAmbientLightColor("blue");
                setCurtainPosition(0);
                result = "已设置影院模式：蓝色氛围灯，窗帘关闭";
                break;

            case "sleep":
                turnOffAllLights();
                setAmbientLightColor("warmwhite");
                setCurtainPosition(0);
                result = "已设置睡眠模式：暖黄色氛围灯，窗帘关闭";
                break;

            case "reading":
                setAmbientLightColor("white");
                setCurtainPosition(90);
                result = "已设置阅读模式：白色氛围灯，窗帘半开";
                break;

            case "party":
                setAmbientLightColor("purple");
                setCurtainPosition(180);
                result = "已设置派对模式：紫色氛围灯，窗帘打开";
                break;

            case "off":
                turnOffAllLights();
                setCurtainPosition(0);
                result = "已关闭所有设备";
                break;

            default:
                return "错误：不支持的场景模式，请使用 welcome/movie/sleep/reading/party/off";
        }

        logger.info("设置场景模式 - 用户ID: {}, 场景: {}", BaseContext.getCurrentId(), scene);
        return result;
    }

    /**
     * 评估温度状态
     */
    private String evaluateTemperature(BigDecimal temperature) {
        if (temperature == null) return "未知";
        if (temperature.compareTo(new BigDecimal("18")) < 0) return "偏冷";
        if (temperature.compareTo(new BigDecimal("24")) < 0) return "舒适";
        if (temperature.compareTo(new BigDecimal("28")) < 0) return "温暖";
        return "偏热";
    }

    /**
     * 评估湿度状态
     */
    private String evaluateHumidity(BigDecimal humidity) {
        if (humidity == null) return "未知";
        if (humidity.compareTo(new BigDecimal("30")) < 0) return "干燥";
        if (humidity.compareTo(new BigDecimal("60")) < 0) return "舒适";
        if (humidity.compareTo(new BigDecimal("80")) < 0) return "湿润";
        return "潮湿";
    }

    /**
     * 评估亮度状态
     */
    private String evaluateLuminance(BigDecimal luminance) {
        if (luminance == null) return "未知";
        if (luminance.compareTo(new BigDecimal("50")) < 0) return "较暗";
        if (luminance.compareTo(new BigDecimal("200")) < 0) return "舒适";
        if (luminance.compareTo(new BigDecimal("500")) < 0) return "明亮";
        return "很亮";
    }

    /**
     * 生成环境建议
     */
    private String generateEnvironmentSuggestions(Data data) {
        StringBuilder suggestions = new StringBuilder();

        if (data.getTemperature() != null) {
            if (data.getTemperature().compareTo(new BigDecimal("28")) > 0) {
                suggestions.append("• 温度较高，建议开启空调或风扇\n");
            } else if (data.getTemperature().compareTo(new BigDecimal("18")) < 0) {
                suggestions.append("• 温度较低，建议增加衣物或开启取暖\n");
            }
        }

        if (data.getHumidity() != null) {
            if (data.getHumidity().compareTo(new BigDecimal("80")) > 0) {
                suggestions.append("• 湿度过高，建议开启除湿模式\n");
            } else if (data.getHumidity().compareTo(new BigDecimal("30")) < 0) {
                suggestions.append("• 湿度过低，建议使用加湿器\n");
            }
        }

        if (data.getLuminance() != null) {
            if (data.getLuminance().compareTo(new BigDecimal("100")) < 0) {
                suggestions.append("• 环境较暗，建议补充照明\n");
            } else if (data.getLuminance().compareTo(new BigDecimal("500")) > 0) {
                suggestions.append("• 环境过亮，建议拉上窗帘\n");
            }
        }

        if (suggestions.length() == 0) {
            suggestions.append("• 当前环境舒适，继续保持\n");
        }

        return suggestions.toString();
    }

    // 公共 MQTT 发送方法（动态主题）
    private String sendMqttMessage(String message) {
        String mac = getCurrentUserDeviceMac();
        String topic = buildDeviceDataTopic(mac);
        return sendMqttMessage(topic, message, 0, false);
    }

    private String sendMqttMessage(String topic, String message, int qos, boolean retained) {
        try {
            providerClient.publish(qos, retained, topic, message);
            logger.debug("MQTT消息发送成功 - 主题: {}, 内容: {}", topic, message);
            return "指令已发送到智能设备";
        } catch (Exception e) {
            logger.error("MQTT消息发送失败 - 主题: {}, 错误: {}", topic, e.getMessage());
            return "设备控制失败: " + e.getMessage();
        }
    }
}