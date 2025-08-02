package com.doublez.feishu.domain;

//私聊消息的payload 类
public class QQMessagePayload {
    private long user_id;
    private String message;

    public QQMessagePayload(long user_id, String message) {
        this.user_id = user_id;
        this.message = message;
    }

    public long getUser_id() {
        return user_id;
    }

    public String getMessage() {
        return message;
    }
}
