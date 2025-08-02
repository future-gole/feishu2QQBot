package com.doublez.feishu.domain;

import java.util.Map;

// 消息段数据类
public class MessageSegment {
    private String type;
    private Map<String, String> data;

    public MessageSegment(String type, Map<String, String> data) {
        this.type = type;
        this.data = data;
    }

    // Getters
    public String getType() { return type; }
    public Map<String, String> getData() { return data; }
}
