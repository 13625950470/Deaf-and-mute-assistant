package com.hip.langchain4jdemo.service;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 百度 API 服务类，封装百度手势识别 API 调用
 */
@Service
public class BaiduApiService {

    // 百度 API 配置
    @Value("${baidu.api.key}")
    private String apiKey;

    @Value("${baidu.api.secret}")
    private String secretKey;

    // 访问令牌缓存
    private static final Map<String, TokenInfo> TOKEN_CACHE = new ConcurrentHashMap<>();

    // 百度 API 端点
    private static final String ACCESS_TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    private static final String GESTURE_RECOGNITION_URL = "https://aip.baidubce.com/rest/2.0/image-classify/v1/gesture";

    // 24 类指定手势
    private static final Map<String, String> GESTURE_MAP = new HashMap<>();

    static {
        GESTURE_MAP.put("One", "One");
        GESTURE_MAP.put("Five", "Five");
        GESTURE_MAP.put("Fist", "Fist");
        GESTURE_MAP.put("OK", "OK");
        GESTURE_MAP.put("Prayer", "Prayer");
        GESTURE_MAP.put("Congratulation", "Congratulation");
        GESTURE_MAP.put("Honour", "Honour");
        GESTURE_MAP.put("Heart_single", "Heart_single");
        GESTURE_MAP.put("Thumb_up", "Thumb_up");
        GESTURE_MAP.put("Thumb_down", "Thumb_down");
        GESTURE_MAP.put("ILY", "ILY");
        GESTURE_MAP.put("Palm_up", "Palm_up");
        GESTURE_MAP.put("Heart_1", "Heart_1");
        GESTURE_MAP.put("Heart_2", "Heart_2");
        GESTURE_MAP.put("Heart_3", "Heart_3");
        GESTURE_MAP.put("Two", "Two");
        GESTURE_MAP.put("Three", "Three");
        GESTURE_MAP.put("Four", "Four");
        GESTURE_MAP.put("Six", "Six");
        GESTURE_MAP.put("Seven", "Seven");
        GESTURE_MAP.put("Eight", "Eight");
        GESTURE_MAP.put("Nine", "Nine");
        GESTURE_MAP.put("Rock", "Rock");
        GESTURE_MAP.put("Insult", "Insult");
    }

    /**
     * 获取访问令牌
     * @return 访问令牌
     * @throws Exception 异常
     */
    public String getAccessToken() throws Exception {
        // 检查缓存中是否有有效的令牌
        TokenInfo tokenInfo = TOKEN_CACHE.get(apiKey);
        if (tokenInfo != null && !tokenInfo.isExpired()) {
            return tokenInfo.getToken();
        }

        // 构建请求参数
        Map<String, Object> params = new HashMap<>();
        params.put("grant_type", "client_credentials");
        params.put("client_id", apiKey);
        params.put("client_secret", secretKey);

        // 发送请求
        HttpResponse response = HttpRequest.get(ACCESS_TOKEN_URL)
                .form(params)
                .execute();

        // 解析响应
        if (response.isOk()) {
            JSONObject json = JSONUtil.parseObj(response.body());
            if (json.containsKey("access_token")) {
                String token = json.getStr("access_token");
                int expiresIn = json.getInt("expires_in", 3600);
                // 缓存令牌，过期时间提前 10 分钟
                TOKEN_CACHE.put(apiKey, new TokenInfo(token, System.currentTimeMillis() + (expiresIn - 600) * 1000));
                return token;
            } else {
                throw new Exception("获取访问令牌失败: " + json.getStr("error_description", "未知错误"));
            }
        } else {
            throw new Exception("获取访问令牌失败: " + response.body());
        }
    }

    /**
     * 识别手势
     * @param imageBase64 Base64 编码的图像数据
     * @return 识别结果
     * @throws Exception 异常
     */
    public JSONObject recognizeGesture(String imageBase64) throws Exception {
        // 获取访问令牌
        String accessToken = getAccessToken();

        // 构建请求参数
        Map<String, Object> params = new HashMap<>();
        params.put("image", imageBase64);

        // 发送请求
        HttpResponse response = HttpRequest.post(GESTURE_RECOGNITION_URL + "?access_token=" + accessToken)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .form(params)
                .execute();

        // 解析响应
        if (response.isOk()) {
            JSONObject json = JSONUtil.parseObj(response.body());
            if (json.containsKey("result")) {
                // 处理识别结果，统一分类逻辑
                processRecognitionResult(json);
                return json;
            } else if (json.containsKey("error_code")) {
                throw new Exception("识别失败: " + json.getStr("error_msg", "未知错误"));
            } else {
                throw new Exception("识别失败: 未知响应格式");
            }
        } else {
            throw new Exception("识别失败: " + response.body());
        }
    }

    /**
     * 处理识别结果，统一分类逻辑
     * @param result 识别结果
     */
    private void processRecognitionResult(JSONObject result) {
        // 获取结果数组
        cn.hutool.json.JSONArray resultArray = result.getJSONArray("result");
        if (resultArray != null) {
            for (int i = 0; i < resultArray.size(); i++) {
                JSONObject item = resultArray.getJSONObject(i);
                String classname = item.getStr("classname");
                
                // 检查是否为指定的 24 类手势
                if (!GESTURE_MAP.containsKey(classname) && !"face".equals(classname)) {
                    // 非指定手势统一划分为 "other"
                    item.put("classname", "other");
                }
            }
        }
    }

    /**
     * 令牌信息类
     */
    private static class TokenInfo {
        private final String token;
        private final long expireTime;

        public TokenInfo(String token, long expireTime) {
            this.token = token;
            this.expireTime = expireTime;
        }

        public String getToken() {
            return token;
        }

        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }
}
