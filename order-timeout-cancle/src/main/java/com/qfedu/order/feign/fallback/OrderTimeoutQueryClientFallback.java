package com.qfedu.order.feign.fallback;

import com.qfedu.order.feign.OrderTimeoutQueryClient;
import com.qfedu.fmmall.beans.Orders;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderTimeoutQueryClientFallback implements OrderTimeoutQueryClient {

    @Override
    public List<Orders> query() {
        System.out.println("order-timeout-query ~~~~~ 服务降级");
        // 降级就返回一个空集合，避免 NPE
        return new ArrayList<>();
    }
}