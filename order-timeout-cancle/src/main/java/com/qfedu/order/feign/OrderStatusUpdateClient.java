package com.qfedu.order.feign;

import com.qfedu.fmmall.beans.Orders;
import com.qfedu.order.feign.fallback.OrderStatusUpdateClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        value = "order-status-update",
        fallback = OrderStatusUpdateClientFallback.class
)
public interface OrderStatusUpdateClient {

    @PutMapping("/order/status/update")
    int update(@RequestBody Orders order);
}