package com.qfedu.order.controller;

import com.qfedu.order.service.ReveiveMsgFromMQService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/debug")
public class DebugTimeoutCancelController {

    @Autowired
    private ReveiveMsgFromMQService receiveMsgFromMQService;

    // 直接模拟 MQ 消费
    @GetMapping("/timeout-cancel/{orderId}")
    public String testTimeoutCancel(@PathVariable("orderId") String orderId) {
        try {
            // 这里调用的就是你原来 @RabbitHandler 里的逻辑
            receiveMsgFromMQService.checkAndCancleOrder(orderId);
            return "OK";
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }
}