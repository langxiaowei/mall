package com.qfedu.api.service.feign.factory;

import com.qfedu.api.service.feign.OrderitemAddClient;
import com.qfedu.fmmall.beans.ShoppingCartVO;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class OrderitemAddClientFallbackFactory implements FallbackFactory<OrderitemAddClient> {

    @Override
    public OrderitemAddClient create(Throwable cause) {
        return new OrderitemAddClient() {
            @Override
            public int addOrderItem(List<ShoppingCartVO> list, String orderId) {
                log.error("[orderitem-add 调用失败触发降级] 原因: {}", cause.getMessage(), cause);
                // 返回 0 表示插入失败
                return 0;
            }
        };
    }
}