package com.qfedu.stock.service.feign;

import com.qfedu.fmmall.beans.OrderItem;
import com.qfedu.stock.service.feign.fallback.OrderItemQueryClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

// 指定 fallback
@FeignClient(value = "orderitem-query", fallback = OrderItemQueryClientFallback.class)
public interface OrderItemQueryClient {

    // 路径一定要和 orderitem-query 的 Controller 完全一样
    @GetMapping("/orderitem/query/{orderId}")
    List<OrderItem> query(@PathVariable("orderId") String orderId);
}