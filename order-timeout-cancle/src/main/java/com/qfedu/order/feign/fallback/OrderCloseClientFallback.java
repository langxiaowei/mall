package com.qfedu.order.feign.fallback;

import com.qfedu.fmmall.vo.ResultVO;
import com.qfedu.fmmall.vo.ResStatus;
import com.qfedu.order.feign.OrderCloseClient;
import org.springframework.stereotype.Component;

@Component
public class OrderCloseClientFallback implements OrderCloseClient {

    @Override
    public ResultVO close(String orderId, int closeType) {
        System.out.println("order-close ~~~~~ 服务降级, orderId=" + orderId);
        // 这里按你项目的 ResultVO 构造方法写
        return new ResultVO(ResStatus.NO, "order-close 服务降级，关闭订单失败", null);
    }
}