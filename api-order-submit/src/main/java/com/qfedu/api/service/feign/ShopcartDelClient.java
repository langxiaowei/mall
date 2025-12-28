package com.qfedu.api.service.feign;

import com.qfedu.api.service.feign.factory.ShopcartDelClientFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "shopcart-del",fallbackFactory = ShopcartDelClientFallbackFactory.class)
public interface ShopcartDelClient {

    @DeleteMapping("/shopcart/del")
    public int delete(@RequestParam("cids") String cids);

}
