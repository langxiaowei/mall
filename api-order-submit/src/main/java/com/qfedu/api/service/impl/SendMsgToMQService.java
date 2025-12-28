package com.qfedu.api.service.impl;


import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SendMsgToMQService {

    @Autowired
    private AmqpTemplate amqpTemplate;

    public void sendMsg(String orderId) {
        // 发送“下单成功”的延时消息，消息体只放 orderId 即可
        amqpTemplate.convertAndSend(
                "order.close.delay.exchange",
                "order.close.delay",
                orderId
        );
    }
}
