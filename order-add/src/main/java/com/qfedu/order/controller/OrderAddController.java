package com.qfedu.order.controller;
import java.util.concurrent.TimeUnit;
import com.qfedu.fmmall.beans.Orders;
import com.qfedu.fmmall.beans.ShoppingCartVO;
import com.qfedu.fmmall.vo.ResultVO;
import com.qfedu.order.service.OrderAddService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
@RestController
public class OrderAddController {
    @Autowired(required = false)
    private StringRedisTemplate redis;
    @Autowired
    private OrderAddService orderAddService;
    @PostMapping("/order/save")
    //@RequestBody Orders order
    //@Valid @RequestBody OrderSubmitDTO dto
    public ResultVO<List<ShoppingCartVO>> saveOrder(
            @RequestBody Orders order,
            @RequestParam("cids") String cids,
            @RequestHeader(value = "x-user-id", required = false) String uid,
            @RequestHeader(value = "Idempotency-Key", required = false) String idemKey // 👈 直接接
    ) {
        if (uid == null){
            return new ResultVO<>(401, "未授权用户", null);
        }
        // ---- 幂等校验：同一用户 + Key 在 TTL 内只允许一次 ----
        if (idemKey != null && redis != null) {
            String cacheKey = "idem:order:" + uid + ":" + idemKey;
            Boolean ok = redis.opsForValue()
                    .setIfAbsent(cacheKey, "1", 2, TimeUnit.MINUTES);
            if (Boolean.FALSE.equals(ok)) {
                return new ResultVO<>(409, "请勿重复提交", null);
            }
        }

        if (order.getUserId() == null) {
            order.setUserId(uid);
        }
        System.out.println("准备调用 orderAddService.save(...)");
        // 执行业务
        List<ShoppingCartVO> carts = orderAddService.save(order, cids);

        // ❗❗ 返回成功
        return new ResultVO<>(200, "OK", carts);
    }
}
