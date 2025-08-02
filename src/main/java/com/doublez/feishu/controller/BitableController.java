package com.doublez.feishu.controller;




import com.doublez.feishu.service.BitableService;
import com.doublez.feishu.service.FeishuService;
import com.doublez.feishu.service.QQService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@Slf4j
@RestController
@RequestMapping("/feishu")
public class BitableController {

    @Autowired
    private  BitableService bitableService;

    @Autowired
    private QQService qqService;

    @Autowired
    private FeishuService feishuService;

    public BitableController(BitableService bitableService) {
        this.bitableService = bitableService;
    }

    @RequestMapping("/group")
    public String getLatestRecordToGroup() {
        String formattedMsg = bitableService.getLatestRecord();

        log.info("格式化成功");
        try {
            //发送群聊
            qqService.sendGroupMessageToQQ(formattedMsg);
        } catch (Exception e) {
            String errorMsg = "发送失败: " + e.getMessage();
            feishuService.sendFailureNotification(errorMsg, formattedMsg);
        }

        System.out.println("发送成功");
        return "success";
    }

    @RequestMapping("/atGroup")
    public String getLatestRecordAtToGroup() {
        String formattedMsg = bitableService.getLatestRecord();

        log.info("格式化成功");
        try {
            //发送群聊
            qqService.sendAtAllMessageToQQ(formattedMsg);
        } catch (Exception e) {
            String errorMsg = "发送失败: " + e.getMessage();
            feishuService.sendFailureNotification(errorMsg, formattedMsg);
        }

        System.out.println("发送成功");
        return "success";
    }

    @RequestMapping("/private")
    public String getLatestRecordToPrivate() {
        String formattedMsg = bitableService.getLatestRecord();

        //发送群聊
        qqService.sendMessageToQQ(formattedMsg);

        System.out.println("发送成功");
        return "success";
    }

    @RequestMapping("/success")
    public String success() {
        return "success";
    }
}