package com.qfedu.api.service.feign.factory;

import com.qfedu.api.service.feign.StockUpdateClient;
import com.qfedu.fmmall.beans.ProductSku;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class StockUpdateClientFallbackFactory implements FallbackFactory<StockUpdateClient> {

    @Override
    public StockUpdateClient create(Throwable cause) {
        return new StockUpdateClient() {
            @Override
            public int update(List<ProductSku> skus) {
                log.error("[stock-update 调用失败触发降级] 原因: {}", cause.getMessage(), cause);
                // 返回 0 表示更新库存失败
                return 0;
            }
        };
    }
}