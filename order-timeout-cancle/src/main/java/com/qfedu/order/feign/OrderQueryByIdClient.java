package com.qfedu.order.feign;

import com.qfedu.fmmall.beans.Orders;
import com.qfedu.order.feign.fallback.OrderQueryByIdClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        value = "order-querybyid",
        fallback = OrderQueryByIdClientFallback.class
)
public interface OrderQueryByIdClient {

    @GetMapping("/order/query/{orderId}")
    Orders query(@PathVariable("orderId") String orderId);
}