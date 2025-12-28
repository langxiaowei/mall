package com.qfedu.order.feign.fallback;

import com.qfedu.order.feign.OrderStatusUpdateClient;
import com.qfedu.fmmall.beans.Orders;   // 用你的 Orders 实际包名
import org.springframework.stereotype.Component;

@Component
public class OrderStatusUpdateClientFallback implements OrderStatusUpdateClient {

    @Override
    public int update(Orders order) {
        System.out.println("order-status-update ~~~~~ 服务降级, orderId="
                + (order == null ? "null" : order.getOrderId()));
        return 0;
    }
}