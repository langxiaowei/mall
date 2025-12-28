package com.qfedu.order.service.impl;
import com.qfedu.fmmall.beans.ShoppingCartVO;
import com.qfedu.fmmall.beans.Orders;
import com.qfedu.order.dao.OrdersMapper;
import com.qfedu.order.service.OrderAddService;
import com.qfedu.order.service.feign.StockQueryClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class OrderAddServiceImpl implements OrderAddService {

    @Autowired
    private StockQueryClient stockQueryClient;

    @Autowired
    private OrdersMapper ordersMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ShoppingCartVO> save(Orders order, String cids) {

        System.out.println("=== OrderAddService.save() 开始 ===");
        System.out.println("入参 order = " + order);
        System.out.println("入参 cids  = " + cids);

        // 1. 查询购物车
        List<ShoppingCartVO> list = stockQueryClient.query(cids);
        System.out.println("stockQueryClient.query 返回：" + (list == null ? "null" : "size=" + list.size()));

        if (list == null || list.isEmpty()) {
            System.out.println("购物车为空，直接返回 null");
            return null;
        }

        // 2. 校验库存 & 拼接标题
        boolean enough = true;
        StringBuilder untitled = new StringBuilder();
        for (ShoppingCartVO sc : list) {
            System.out.println("遍历购物车条目：skuId=" + sc.getSkuId()
                    + ", cartNum=" + sc.getCartNum()
                    + ", skuStock=" + sc.getSkuStock());

            if (Integer.parseInt(sc.getCartNum()) > sc.getSkuStock()) {
                System.out.println("库存不足");
                enough = false;
                break;
            }
            untitled.append(sc.getProductName()).append(",");
        }

        if (!enough) {
            System.out.println("库存不够，返回 null");
            return null;
        }

        // 3. 保存订单（这里只保存主订单）
        System.out.println("使用外部传入的 orderId = " + order.getOrderId());

        String title = untitled.length() > 0
                ? untitled.substring(0, untitled.length() - 1)
                : "";
        order.setUntitled(title);
        System.out.println("订单标题 untitled = " + title);

        order.setStatus("1"); // 未支付
        order.setCreateTime(new Date());
        order.setUpdateTime(new Date());

        System.out.println("订单基础字段设置完毕");

        int inserted = ordersMapper.insert(order);
        System.out.println("ordersMapper.insert 返回值 = " + inserted);

        if (inserted <= 0) {
            System.out.println("插入订单失败");
            return null;
        }

        System.out.println("=== OrderAddService.save() 完成（仅保存主订单） ===");

        // 返回购物车列表，让 api-order-submit 继续后续流程
        return list;
    }
}