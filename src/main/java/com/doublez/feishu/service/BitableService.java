package com.doublez.feishu.service;



import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lark.oapi.Client;
import com.lark.oapi.core.request.RequestOptions;
import com.lark.oapi.service.bitable.v1.model.*;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
public class BitableService {

    private final Client feishuClient;

    @Value("${feishu.app-token}")
    private String appToken;

    @Value("${feishu.table-id}")
    private String tableId;


    // 修改构造函数
    public BitableService(Client feishuClient) {
        this.feishuClient = feishuClient;
    }

    /**
     * 查询最新一条记录（按创建时间倒序）
     */
    public String getLatestRecord() {
        try {
            // 1. 构建请求（按 Id 倒序，取第一条）
            SearchAppTableRecordReq req = SearchAppTableRecordReq.newBuilder()
                    .appToken(appToken)
                    .tableId(tableId)
                    .pageSize(1)
                    .searchAppTableRecordReqBody(
                            SearchAppTableRecordReqBody.newBuilder()
                                    .sort(new Sort[]{
                                            Sort.newBuilder()
                                                    .fieldName("Id") // 确保字段名正确
                                                    .desc(true)
                                                    .build()
                                    })
                                    .build()
                    )
                    .build();

            // 2. 发送请求（使用 tenant_access_token）
            SearchAppTableRecordResp resp = feishuClient.bitable().v1().appTableRecord().search(req);

            // 3. 处理响应
            // 获取格式化消息
//            System.out.println(resp);
            return processResponse(resp);
//            System.out.println(formattedMsg);

        }catch (Exception e){
            throw new RuntimeException("查询失败", e);
        }
    }

    private String processResponse(SearchAppTableRecordResp resp) {
        if (!resp.success()) {
            throw new RuntimeException("飞书 API 错误: " + resp.getMsg());
        }

        // 获取第一条记录的字段数据
        Map<String, Object> fields = resp.getData().getItems()[0].getFields();

        // 构建格式化消息

        // 1. 基础信息
        StringBuilder message = new StringBuilder();
        message.append(String.format("【%s】招募新成员:\n\n", fields.get("比赛名称")));
        message.append(setTextContent(fields,"选题方向/项目简介: %s\n","选题方向/项目简介"));
        message.append("-----------------");

        // 2. 团队信息
        message.append("\n【团队信息】\n");
        message.append(setTextContent(fields,"团队基本信息:\n %s\n","团队基本信息"));
        message.append(setTextContent(fields,"团队/项目成就:\n %s\n","团队/项目成就"));

        // 3. 招募信息
        message.append("\n【招募信息】\n");
        message.append(setTextContent(fields,"招募人数: %s人\n","招募人数",true));
        message.append(setTextContent(fields,"招募限制:\n %s\n","招募限制"));
        message.append("\n⭕\uFE0F招募要求:\n"); //这里换行是为了和你的格式一致
        message.append(setTextContent(fields," %s\n","招募要求"));
        message.append(setTextContent(fields,"预计周期: %s\n","预计周期"));

        // 4. 时间信息
        message.append("\n【报名信息】\n");
        message.append(setTextContent(fields,"报名渠道: %s\n","报名渠道"));
        message.append(setTextContent(fields,"报名截止时间: %s\n","报名截止时间",false,true));

        // 5. 其他信息
        message.append("\n【‼\uFE0F注意事项‼\uFE0F】\n");
        message.append(setTextContent(fields,"验证格式: %s\n","验证信息格式"));
        message.append(setTextContent(fields,"未通过通知方式: %s\n","未通过通知方式"));
        message.append(setTextContent(fields,"给报名者的答复时限: %s天\n","给报名者的答复时限(x天）",true));
        message.append(setTextContent(fields,"【其他】\n%s\n","结尾补充的话",false,false));

        return message.toString();
    }
    private String setTextContent(Map<String, Object> fields, String format, String fieldName) {
        return setTextContent(fields,format,fieldName,false,false);
    }

    private String setTextContent(Map<String, Object> fields, String format, String fieldName,boolean isNumber) {
        return setTextContent(fields,format,fieldName,isNumber,false);
    }

    private String setTextContent(Map<String, Object> fields, String format, String fieldName,boolean isNumber,boolean isTime) {
        Object value = fields.get(fieldName);
        if (value != null) {
            String text = extractText(value);
            if(isNumber){
                text = convertScientificNotation(value);
            }
            if(isTime){
                text = formatTimestamp(value);
            }
            return String.format(format, text);
        } else {
            return ""; // 或者返回一个默认值，例如 "暂无"
        }
    }

    /**
     * 提取字段中的文本内容（处理数组字段）
     * 示例输入: [{text="小挑国铜", type="text"}, ...]
     * 示例输出: 小挑国铜, 小挑省金
     */
    private String extractText(Object fieldValue) {
        if (fieldValue == null) {
            return null;
        }

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode nodes = objectMapper.valueToTree(fieldValue);
            List<String> texts = new ArrayList<>();
            for (JsonNode node : nodes) {
                texts.add(node.get("text").asText());
            }
            return String.join(" ", texts);
        } catch (IllegalArgumentException e) {
            return fieldValue.toString(); // 非数组直接返回
        }
    }

    /**
     * 处理科学计数法时间戳（如 1.74179034E12 → 1741790340000）
     */
    /**
     * 处理科学计数法时间戳（修复错误版本）
     */
    private String formatTimestamp(Object timestamp) {
        if (timestamp == null) {
            return null;
        }

        try {
            // 将时间戳转换为Double类型，然后再转换为Long类型
            long timestampLong = ((Double) timestamp).longValue();

            // 将时间戳从毫秒转换为Date对象
            Date date = new Date(timestampLong);

            // 创建SimpleDateFormat对象
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");

            // 设置时区（如果需要转换为本地时间，请修改TimeZone为"Asia/Shanghai"或其他适合的时区）
//            sdf.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));

            // 格式化日期
            return sdf.format(date);
        } catch (NumberFormatException e) {
            return "时间格式错误";
        }
    }

    /**
     * 转换科学计数法数字（如 2.0 → 2）
     */
    private String convertScientificNotation(Object number) {
        if (number == null) {
            return null;
        }
//        return new BigDecimal(number.toString()).stripTrailingZeros().toPlainString();
        return number.toString().contains(".") ? number.toString().replaceAll("\\.0$", "") : number.toString();
    }

}