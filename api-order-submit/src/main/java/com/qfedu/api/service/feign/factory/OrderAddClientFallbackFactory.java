package com.qfedu.api.service.feign.factory;

import com.qfedu.api.service.feign.OrderAddClient;
import com.qfedu.fmmall.beans.Orders;
import com.qfedu.fmmall.beans.ShoppingCartVO;
import com.qfedu.fmmall.vo.ResultVO;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class OrderAddClientFallbackFactory implements FallbackFactory<OrderAddClient> {

    @Override
    public OrderAddClient create(Throwable cause) {
        return new OrderAddClient() {

            @Override
            public ResultVO<List<ShoppingCartVO>> saveOrder(Orders order,
                                      String cids,
                                      String userId,
                                      String idemKey) {
                log.error("【order-add 调用失败触发降级】原因：{}", cause.getMessage(), cause);
                // 降级时统一返回一个失败的 ResultVO
                return new ResultVO<>(500,
                        "order-add 调用失败触发降级：" + cause.getMessage(),
                        null);
            }
        };
    }
}