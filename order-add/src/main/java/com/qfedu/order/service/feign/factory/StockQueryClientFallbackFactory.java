package com.qfedu.order.service.feign.factory;

import com.qfedu.fmmall.beans.ShoppingCartVO;
import com.qfedu.order.service.feign.StockQueryClient;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class StockQueryClientFallbackFactory implements FallbackFactory<StockQueryClient> {

    @Override
    public StockQueryClient create(final Throwable cause) {

        return new StockQueryClient() {
            @Override
            public List<ShoppingCartVO> query(String cids) {
                log.error("[stock-query 调用失败触发降级] 原因: {}", cause.getMessage(), cause);
                // 查询库存失败，返回 null，业务层自己判空处理
                return null;
            }
        };
    }
}