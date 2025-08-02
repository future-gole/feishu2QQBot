package com.doublez.feishu.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Service
public class FeishuService {

    @Value("${feishu.webhook.url}")
    private String webhookUrl;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper; // 注入 Jackson 的 ObjectMapper

    @Async
    public void sendFailureNotification(String errorMsg, String originalContent) {
        try {
            // 使用 Jackson 构建 JSON
            ObjectNode message = objectMapper.createObjectNode();
            message.put("msg_type", "interactive");

            ObjectNode card = objectMapper.createObjectNode();
            card.set("config", objectMapper.createObjectNode().put("wide_screen_mode", true));

            // 构造内容部分
            ObjectNode content = objectMapper.createObjectNode()
                    .put("tag", "div")
                    .set("text", objectMapper.createObjectNode()
                            .put("tag", "lark_md")
                            .put("content", "🚨 **消息发送失败告警**\n\n" +
                                    "▫ 错误信息：`" + errorMsg + "`\n" +
                                    "▫ 原始内容：\n" + originalContent));

            // 构造头部
            ObjectNode header = objectMapper.createObjectNode()
                    .set("title", objectMapper.createObjectNode()
                            .put("tag", "plain_text")
                            .put("content", "系统告警"));

            ArrayNode elements = objectMapper.createArrayNode().add(content);
            card.set("elements", elements);
            card.set("header", header);

            message.set("card", card);

            // 发送请求
            ResponseEntity<String> response = restTemplate.postForEntity(
                    webhookUrl,
                    message.toString(), // 直接转字符串
                    String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                System.err.println("飞书通知发送失败: " + response.getBody());
            }
        } catch (Exception e) {
            System.err.println("飞书请求异常: " + e.getMessage());
        }
    }
}