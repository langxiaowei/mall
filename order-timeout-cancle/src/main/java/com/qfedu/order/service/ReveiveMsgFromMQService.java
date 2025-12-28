package com.qfedu.order.service;

import com.github.wxpay.sdk.WXPay;
import com.qfedu.fmmall.beans.Orders;
import com.qfedu.fmmall.vo.ResultVO;
import com.qfedu.order.config.MyPayConfig;
import com.qfedu.order.feign.OrderCloseClient;
import com.qfedu.order.feign.OrderQueryByIdClient;
import com.qfedu.order.feign.OrderStatusUpdateClient;
import com.qfedu.order.feign.OrderTimeoutQueryClient;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RabbitListener(queues = "order.close.dead.queue")
public class ReveiveMsgFromMQService {

    @Autowired
    private OrderTimeoutQueryClient orderTimeoutQueryClient;

    private WXPay wxPay = new WXPay(new MyPayConfig());
    @Autowired
    private OrderStatusUpdateClient orderStatusUpdateClient;
    @Autowired
    private OrderCloseClient orderCloseClient;

    @Autowired
    private OrderQueryByIdClient orderQueryByIdClient;

    @RabbitHandler
    //这两个参数是由 Spring AMQP（Spring 对 RabbitMQ 的封装）自动注入的
    //Channel：表示当前消费者和 RabbitMQ 服务器之间的连接通道
    //Message：表示当前接收到的消息对象，里面包含消息体、消息属性等。
    public void checkAndCancleOrder(String orderId) throws IOException {
//        try {
//            //1.根据订单编号查询当前订单信息
//            Orders order = orderQueryByIdClient.query(orderId);
//            if( order != null && "1".equals( order.getStatus() )){
//                HashMap<String, String> params = new HashMap<>();
//                params.put("out_trade_no", order.getOrderId());
//                //只需要你传一个参数（订单号），微信服务器会根据这个订单号返回完整的支付结果数据。
//                Map<String, String> resp = wxPay.orderQuery(params);
//                if("SUCCESS".equalsIgnoreCase(resp.get("trade_state"))){
//                    //2.1 如果订单已经支付，则修改订单状态为"代发货/已支付"  status = 2
//                    Orders updateOrder = new Orders();
//                    updateOrder.setOrderId(order.getOrderId());
//                    updateOrder.setStatus("2");
//                    //调用 order-status-update 服务，修改订单状态为2
//                    int j = orderStatusUpdateClient.update(updateOrder);
//                }else if("NOTPAY".equalsIgnoreCase(resp.get("trade_state"))){
//                    //2.2 如果确实未支付 则取消订单：
//                    //  a.向微信支付平台发送请求，关闭当前订单的支付链接
//                    Map<String, String> map = wxPay.closeOrder(params);
//                    // b.关闭订单
//                    ResultVO closeResult = orderCloseClient.close(order.getOrderId(), 1);
//                    System.out.println("关闭订单结果：" + closeResult);
//                }
//            }
//            //deliveryTag：这条消息的唯一编号；
//            //false：只确认当前这一条消息；
//            //作用：告诉 RabbitMQ，“我处理完了，可以删掉这条消息了”。
//            channel.basicAck( message.getMessageProperties().getDeliveryTag(),false);
//        } catch (Exception e) {
//            e.printStackTrace();
//            //第一个参数：消息编号；
//            //第二个参数 false：只处理当前这一条；
//            //第三个参数 true：表示消息重新放回队列（requeue）；
//            //作用：告诉 RabbitMQ，“我这条没处理好，请稍后再发给我一次”。
//            channel.basicNack( message.getMessageProperties().getDeliveryTag(),false,true);
//        }
        try {
            // 1. 查一下当前订单状态
            Orders order = orderQueryByIdClient.query(orderId);

            // 只处理 “待支付” 的订单（status = 1）
            if (order != null && "1".equals(order.getStatus())) {

                // 2. 远程调用 order-close 服务，closeType = 1 表示超时未支付
                ResultVO closeResult =
                        orderCloseClient.close(order.getOrderId(), 1);

                System.out.println("[TIMEOUT] 超时关闭订单结果 = " + closeResult);
            } else {
                System.out.println("[TIMEOUT] 订单已不是待支付状态，忽略，orderId=" + orderId);
            }

            // 使用默认 AUTO ack，不需要手动 ack

        } catch (Exception e) {
            e.printStackTrace();
            // 有异常时，Spring AMQP 默认会重试/重新入队，这里先不强行控制重试策略
        }
    }
}
