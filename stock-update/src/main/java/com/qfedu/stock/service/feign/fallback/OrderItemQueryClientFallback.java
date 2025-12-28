package com.qfedu.stock.service.feign.fallback;

import com.qfedu.fmmall.beans.OrderItem;
import com.qfedu.stock.service.feign.OrderItemQueryClient;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class OrderItemQueryClientFallback implements OrderItemQueryClient {

    @Override
    public List<OrderItem> query(String orderId) {
        System.out.println("[STOCK][FeignFallback] orderitem-query 服务不可用，orderId=" + orderId);
        // 降级时返回空列表，后续业务自己判断 null / size==0
        return Collections.emptyList();
    }
}