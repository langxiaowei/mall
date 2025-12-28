package com.qfedu.api.service.feign;

import com.qfedu.api.service.feign.factory.OrderAddClientFallbackFactory;
import com.qfedu.fmmall.beans.Orders;
import com.qfedu.fmmall.beans.ShoppingCartVO;
import com.qfedu.fmmall.vo.ResultVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "order-add",fallbackFactory = OrderAddClientFallbackFactory.class)
public interface OrderAddClient {

    @PostMapping("/order/save")
    public ResultVO<List<ShoppingCartVO>> saveOrder(@RequestBody Orders order, @RequestParam("cids") String cids,
                                                    @RequestHeader("x-user-id") String userId,
                                                    @RequestHeader("Idempotency-Key") String idemKey);

}
