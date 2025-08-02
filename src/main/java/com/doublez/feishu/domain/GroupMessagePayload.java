package com.doublez.feishu.domain;

import java.util.Collections;
import java.util.List;

// 群聊消息负载类（新增消息段支持）
public class GroupMessagePayload {
    private long group_id;
    private List<MessageSegment> message; // 改为消息段列表

    // 构造函数重载：支持直接传入字符串（自动转为文本消息段）
    public GroupMessagePayload(long group_id, String text) {
        this.group_id = group_id;
        this.message = Collections.singletonList(
                new MessageSegment("text", Collections.singletonMap("text", text))
        );
    }

    // 构造函数：直接使用消息段列表
    public GroupMessagePayload(long group_id, List<MessageSegment> messageSegments) {
        this.group_id = group_id;
        this.message = messageSegments;
    }

    // Getters
    public long getGroup_id() { return group_id; }
    public List<MessageSegment> getMessage() { return message; }
}