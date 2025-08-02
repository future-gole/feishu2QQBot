package com.doublez.feishu.service;

import com.doublez.feishu.QQMessageSendException;
import com.doublez.feishu.domain.GroupMessagePayload;
import com.doublez.feishu.domain.MessageSegment;
import com.doublez.feishu.domain.QQMessagePayload;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@ConfigurationProperties(prefix = "napcatqq")
public class QQService {

    @Setter
    private String privateUrl;

    @Setter
    private String groupUrl;

    @Setter
    private List<Long> groupIds;


    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public QQService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    public void sendMessageToQQ(String message)  throws RuntimeException {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Create a payload object
            QQMessagePayload payload = new QQMessagePayload(1624475081, message);

            // Convert payload object to JSON string
            String jsonPayload = objectMapper.writeValueAsString(payload);

            HttpEntity<String> request = new HttpEntity<>(jsonPayload, headers);

            // Send the HTTP request
            restTemplate.postForObject(privateUrl, request, String.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 发送群消息（支持字符串或预构造的消息段列表）
     * @param message 可以是String文本 或 List<MessageSegment>复合消息
     */
    public void sendGroupMessageToQQ(Object message, List<Long> groupIds) {
        List<String> errors = new ArrayList<>();

        for (Long groupId : groupIds) {
            try {
                // 构造消息负载（自动处理消息类型）
                GroupMessagePayload payload = (message instanceof String) ?
                        new GroupMessagePayload(groupId, (String) message) :
                        new GroupMessagePayload(groupId, (List<MessageSegment>) message);

                String jsonPayload = objectMapper.writeValueAsString(payload);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                restTemplate.postForObject(groupUrl, new HttpEntity<>(jsonPayload, headers), String.class);

                TimeUnit.SECONDS.sleep(3);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                errors.add("操作中断: " + groupId);
            } catch (Exception e) {
                errors.add("群 " + groupId + " 发送失败: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }

        if (!errors.isEmpty()) {
            throw new QQMessageSendException(String.join("; ", errors));
        }
    }

    /**
     * 发送@全体消息的快捷方法
     * @param text 消息文本内容
     */
    public void sendAtAllMessageToQQ(String text, List<Long> groupIds) {
        List<MessageSegment> segments = new ArrayList<>();
        // 添加@全体消息段
        segments.add(new MessageSegment("at", Collections.singletonMap("qq", "all")));
        // 添加文本消息段
        segments.add(new MessageSegment("text", Collections.singletonMap("text", "\n" + text)));

        sendGroupMessageToQQ(segments, groupIds);
    }

    // 保留原字符串消息的便捷方法
    public void sendGroupMessageToQQ(String message) {
        sendGroupMessageToQQ(message, this.groupIds);
    }

    // 保留原字符串消息的便捷方法
    public void sendAtAllMessageToQQ(String message) {
        sendAtAllMessageToQQ(message, this.groupIds);
    }
}



