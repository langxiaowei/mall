package com.qfedu.order.feign.fallback;

import com.qfedu.order.feign.OrderQueryByIdClient;
import com.qfedu.fmmall.beans.Orders;
import org.springframework.stereotype.Component;

@Component
public class OrderQueryByIdClientFallback implements OrderQueryByIdClient {

    @Override
    public Orders query(String orderId) {
        System.out.println("[TIMEOUT][fallback] 调用 order-querybyid 失败, orderId=" + orderId);
        return null;   // 降级时返回 null 更合理
    }
}