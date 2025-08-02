package com.doublez.feishu;

// 自定义异常类
public class QQMessageSendException extends RuntimeException {
    public QQMessageSendException(String message) {
        super(message);
    }
}