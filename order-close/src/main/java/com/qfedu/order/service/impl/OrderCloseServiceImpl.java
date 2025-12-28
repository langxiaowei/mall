package com.qfedu.order.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qfedu.fmmall.beans.Orders;
import com.qfedu.order.dao.EventPublishMapper;
import com.qfedu.order.entity.EventPublish;
import com.qfedu.order.service.OrderCloseService;
import com.qfedu.order.service.feign.OrderStatusUpdateClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class OrderCloseServiceImpl implements OrderCloseService {

    @Autowired
    private OrderStatusUpdateClient orderStatusUpdateClient;

    @Autowired
    private EventPublishMapper eventPublishMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeOrder(String orderId, int closeType) {
        System.out.println("[ORDER-CLOSE][Service] closeOrder, orderId=" + orderId + ", closeType=" + closeType);

        // 1. 调用 order-status-update 服务，把订单状态改成 6（已关闭）
        Orders order = new Orders();
        order.setOrderId(orderId);
        order.setStatus("6");
        order.setCloseType(closeType);

        int i = orderStatusUpdateClient.update(order);
        System.out.println("[ORDER-CLOSE] 1. 修改订单状态完成 i=" + i);

        // 修改失败，直接返回
        if (i <= 0) {
            throw new RuntimeException("关闭订单失败：order-status-update 修改失败");
        }

        // 2. 构造事件 payload，只带 orderId 即可
        OrderClosedPayload payloadObj = new OrderClosedPayload();
        payloadObj.setOrderId(orderId);

        String payloadJson;
        try {
            payloadJson = objectMapper.writeValueAsString(payloadObj);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("序列化订单关闭事件失败", e);
        }

        // 3. 往 t_event_publish 插入一条 ORDER_CLOSED 事件
        Date now = new Date();
        EventPublish event = new EventPublish();
        event.setEventType("ORDER_CLOSED");
        event.setBizKey(orderId);
        event.setPayload(payloadJson);
        event.setStatus("NEW");       // NEW: 待发送
        event.setRetryCount(0);
        event.setCreateTime(now);
        event.setUpdateTime(now);

        eventPublishMapper.insertSelective(event);
        System.out.println("[ORDER-CLOSE] 2. 订单关闭事件已入库, eventId=" + event.getId());

    }

    /**
     * 订单关闭事件的消息体结构
     */
    public static class OrderClosedPayload {
        private String orderId;

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }
    }
}