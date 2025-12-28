package com.qfedu.api.service.feign.factory;

import com.qfedu.api.service.feign.ShopcartDelClient;
import feign.hystrix.FallbackFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ShopcartDelClientFallbackFactory implements FallbackFactory<ShopcartDelClient> {

    @Override
    public ShopcartDelClient create(Throwable cause) {
        return new ShopcartDelClient() {
            @Override
            public int delete(String cids) {
                log.error("[shopcart-del 调用失败触发降级] 原因: {}", cause.getMessage(), cause);
                // 返回 0 表示删除失败
                return 0;
            }
        };
    }
}