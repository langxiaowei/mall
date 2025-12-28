package com.qfedu.api.service.impl;

import com.qfedu.api.service.OrderSubmitService;
import com.qfedu.api.service.feign.OrderAddClient;
import com.qfedu.api.service.feign.OrderitemAddClient;
import com.qfedu.api.service.feign.ShopcartDelClient;
import com.qfedu.api.service.feign.StockUpdateClient;
import com.qfedu.fmmall.beans.Orders;
import com.qfedu.fmmall.beans.ProductSku;
import com.qfedu.fmmall.beans.ShoppingCartVO;
import com.qfedu.fmmall.vo.ResultVO;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OrderSubmitServiceImpl implements OrderSubmitService {

    @Autowired
    private OrderAddClient orderAddClient;
    @Autowired
    private OrderitemAddClient orderitemAddClient;
    @Autowired
    private StockUpdateClient stockUpdateClient;
    @Autowired
    private ShopcartDelClient shopcartDelClient;

    @Override
    @GlobalTransactional(name = "order-submit-tx", rollbackFor = Exception.class)
    public Map<String, String> addOrder(String cids, Orders order,String userId,String idemKey){

        // 1. 生成订单号等基础信息
        String orderId = UUID.randomUUID().toString().replace("-", "");
        order.setOrderId(orderId);


        // 2. 保存订单（内部会校验库存）  order-add
        ResultVO<List<ShoppingCartVO>> vo =
                orderAddClient.saveOrder(order, cids, userId, idemKey);

        if (vo == null || vo.getCode() != 200) {
            throw new RuntimeException("order-add 服务失败: " + (vo == null ? "null" : vo.getMsg()));
        }

        List<ShoppingCartVO> carts = vo.getData();
        System.out.println("orderAddClient.saveOrder 返回 carts = " +
                (carts == null ? "null" : ("size=" + carts.size())));

        if (carts == null || carts.size() == 0) {
            throw new RuntimeException("保存订单失败或购物车为空，触发全局回滚");
        }

            // 3. 保存订单快照  orderitem-add
        int itemCount = orderitemAddClient.addOrderItem(carts, orderId);
        System.out.println("orderitemAddClient.addOrderItem 返回 itemCount = " + itemCount);
        if (itemCount <= 0) {
            throw new RuntimeException("保存订单项失败，触发全局回滚");
        }

        // 4. 组装要扣减库存的 sku 列表，并调用 stock-update
        List<ProductSku> skus = new ArrayList<>();

        for (ShoppingCartVO sc : carts) {
            String skuId = sc.getSkuId();
            int buyNum = Integer.parseInt(sc.getCartNum()); // 购物车里买了多少件

            // 本地做一个“预检查”，避免明显不足还白白发一次远程请求
            if (sc.getSkuStock() < buyNum) {
                throw new RuntimeException("库存不足, skuId=" + skuId);
            }

            ProductSku productSku = new ProductSku();
            productSku.setSkuId(skuId);
            // 约定：这里把本次要扣减的数量暂存在 stock 字段里
            productSku.setStock(buyNum);

            skus.add(productSku);
        }

        // 调用 stock-update 服务，让它自己去做原子扣减 + 分布式锁
        int stockResult = stockUpdateClient.update(skus);
        System.out.println("stockUpdateClient.update 返回 = " + stockResult);

        if (stockResult <= 0) {
            // 只要扣减失败，我们就认为这笔订单有问题，直接抛异常触发全局回滚
            throw new RuntimeException("修改库存失败, 触发全局回滚");
        }

        // 5. 删除购物车  shopcart-del
        int delCount = shopcartDelClient.delete(cids);
        System.out.println("shopcartDelClient.delete 返回 = " + delCount);
        if (delCount <= 0) {
            throw new RuntimeException("删除购物车失败，触发全局回滚");
        }

        // 6. 所有步骤都成功，拼返回给 Controller
        Map<String, String> map = new HashMap<>();
        map.put("orderId", orderId);

        StringBuilder sb = new StringBuilder();
        for (int index = 0; index < carts.size(); index++) {
            sb.append(carts.get(index).getSkuName());
            if (index != carts.size() - 1) {
                sb.append(",");
            }
        }
        map.put("productNames", sb.toString());

        return map;
    }
}