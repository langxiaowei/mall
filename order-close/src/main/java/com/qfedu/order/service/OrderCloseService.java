package com.qfedu.order.service;

public interface OrderCloseService {

    /**
     * 关闭订单
     * @param orderId  订单id
     * @param closeType 关闭类型
     * @return >0 表示成功，否则失败（供内部判断/测试用）
     */
    void closeOrder(String orderId, int closeType);
}