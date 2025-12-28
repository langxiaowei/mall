package com.qfedu.orderitem.controller;

import com.qfedu.fmmall.entity.OrderItem;
import com.qfedu.orderitem.service.OrderItemQueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OrderItemQueryController {

    @Autowired
    private OrderItemQueryService orderItemQueryService;

    @GetMapping("/orderitem/query/{orderId}")
    public List<OrderItem> query(@PathVariable("orderId") String orderId){
        System.out.println("[ORDERITEM-QUERY][Controller] orderId=" + orderId);
        List<OrderItem> orderItems = orderItemQueryService.queryOrderItem(orderId);
        System.out.println("[ORDERITEM-QUERY][Controller] size=" + (orderItems==null?0:orderItems.size()));
        return orderItems;
    }

}
