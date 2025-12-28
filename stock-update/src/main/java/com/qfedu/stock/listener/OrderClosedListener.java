package com.qfedu.stock.listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.qfedu.fmmall.beans.OrderItem;
import com.qfedu.fmmall.beans.ProductSku;
import com.qfedu.stock.config.RabbitConfig;
import com.qfedu.stock.dao.EventConsumeMapper;
import com.qfedu.stock.entity.EventConsume;
import com.qfedu.stock.service.StockUpdateService;
import com.qfedu.stock.service.feign.OrderItemQueryClient;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class OrderClosedListener {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EventConsumeMapper eventConsumeMapper;

    @Autowired
    private StockUpdateService stockUpdateService;

    @Autowired
    private OrderItemQueryClient orderItemQueryClient;

    /**
     * 监听订单关闭消息
     */
    @RabbitListener(queues = RabbitConfig.ORDER_CLOSED_QUEUE)
    @Transactional(rollbackFor = Exception.class)
    public void onOrderClosed(String payloadJson) throws Exception {
        OrderClosedPayload payload =
                objectMapper.readValue(payloadJson, OrderClosedPayload.class);
        String orderId = payload.getOrderId();

        System.out.println("[STOCK][Listener] 收到订单关闭消息, orderId=" + orderId);

        // 1. 幂等：尝试插入消费记录
        EventConsume consume = new EventConsume();
        consume.setEventType("ORDER_CLOSED");
        consume.setBizKey(orderId);
        consume.setStatus("DONE");
        consume.setCreateTime(new Date());

        try {
            eventConsumeMapper.insertSelective(consume);
        } catch (DuplicateKeyException e) {
            // 已经处理过了，直接返回，不再加库存
            System.out.println("[STOCK][Listener] 订单已处理过(幂等命中)，orderId=" + orderId);
            return;
        }

        // 2. 查询订单项（你按自己 orderitem-query 的接口改一下）
        List<OrderItem> items = orderItemQueryClient.query(orderId);
        if (items == null || items.isEmpty()) {
            System.out.println("[STOCK][Listener] 未找到订单项，直接返回");
            return;
        }

        // 3. 组装成 ProductSku 列表
        List<ProductSku> skus = new ArrayList<>();
        for (OrderItem item : items) {
            ProductSku sku = new ProductSku();
            sku.setSkuId(item.getSkuId());
            // 这里约定 stock 字段里放“要加回去的数量”
            sku.setStock(item.getBuyCounts());
            skus.add(sku);
        }

        // 4. 调用你原来的加库存逻辑（里面已经有锁）
        int result = stockUpdateService.addStock(skus);
        System.out.println("[STOCK][Listener] addStock 结果 = " + result);
        if (result <= 0) {
            throw new RuntimeException("归还库存失败, orderId=" + orderId);
        }
    }

    // MQ 消息体里的结构（和前面 OrderCloseServiceImpl 里的保持一致）
    public static class OrderClosedPayload {
        private String orderId;

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }
    }
}