package com.qfedu.order.controller;
import com.qfedu.fmmall.vo.ResultVO;
import com.qfedu.fmmall.vo.ResStatus;
import com.qfedu.fmmall.entity.Orders;
import com.qfedu.order.service.OrderStatusUpdateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderStatusUpdateController {

    @Autowired
    private OrderStatusUpdateService orderStatusUpdateService;

    @PutMapping("/order/status/update")
    public int update(@RequestBody Orders order) {
        int i = orderStatusUpdateService.updateStatus(order);
        System.out.println("[ORDER-STATUS-UPDATE][Controller] received: " + order);
        return i;
    }
}
