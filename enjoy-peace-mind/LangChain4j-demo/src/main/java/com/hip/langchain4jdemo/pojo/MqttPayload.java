package com.hip.langchain4jdemo.pojo;

import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;

import java.util.HashMap;
import java.util.Map;

public class MqttPayload {
    private final Map<String, Object> fields = new HashMap<>();

    public MqttPayload() {}

    public MqttPayload put(String key, Object value) {
        this.fields.put(key, value);
        return this;
    }

    @JsonAnyGetter
    public Map<String, Object> getFields() {
        return fields;
    }

    @JsonAnySetter
    public void setField(String name, Object value) {
        this.fields.put(name, value);
    }
}