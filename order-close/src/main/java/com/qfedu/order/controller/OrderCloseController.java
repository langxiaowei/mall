package com.qfedu.order.controller;

import com.qfedu.fmmall.vo.ResultVO;
import com.qfedu.fmmall.vo.ResStatus;
import com.qfedu.order.service.OrderCloseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class OrderCloseController {

    @Autowired
    private OrderCloseService orderCloseService;

    @GetMapping("/order/close")
    public ResultVO close(String orderId, int closeType) {
        System.out.println("[ORDER-CLOSE][Controller] orderId=" + orderId + ", closeType=" + closeType);
        try {
            // 成功的话内部抛异常就会回滚，这里只要不抛异常就认为成功
            orderCloseService.closeOrder(orderId, closeType);

            Map<String, Object> data = new HashMap<>();
            data.put("orderId", orderId);
            data.put("closeType", closeType);

            System.out.println("[ORDER-CLOSE][Controller] 关闭订单成功");
            return new ResultVO(ResStatus.OK, "关闭订单成功", data);
        } catch (Exception e) {
            // 这里可以按需打印日志
            e.printStackTrace(); //把异常的完整错误栈打印到控制台 / 日志里
            System.out.println("[ORDER-CLOSE][Controller] 关闭订单失败，error=" + e.getMessage());
            return new ResultVO(ResStatus.NO, "关闭订单失败：" + e.getMessage(), null);
        }
    }
}