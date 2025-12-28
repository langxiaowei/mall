package com.qfedu.order.job;

import com.qfedu.order.config.RabbitConfig;
import com.qfedu.order.dao.EventPublishMapper;
import com.qfedu.order.entity.EventPublish;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tk.mybatis.mapper.entity.Example;

import java.util.Date;
import java.util.List;

@Component
public class OrderClosedEventPublisher {

    @Autowired
    private EventPublishMapper eventPublishMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    // 每 5 秒扫描一次 NEW / FAIL 事件
    @Scheduled(fixedDelay = 5000)
    public void publishEvents() {
        Example example = new Example(EventPublish.class);
        example.createCriteria()
                .andEqualTo("eventType", "ORDER_CLOSED")
                .andIn("status", java.util.Arrays.asList("NEW", "FAIL"));

        List<EventPublish> events = eventPublishMapper.selectByExample(example);
        if (events == null || events.isEmpty()) {
            return;
        }

        for (EventPublish e : events) {
            try {
                rabbitTemplate.convertAndSend(
                        RabbitConfig.ORDER_EVENT_EXCHANGE,
                        RabbitConfig.ORDER_CLOSED_ROUTING_KEY,
                        e.getPayload()
                );
                // 发送成功
                e.setStatus("SENT");
                e.setUpdateTime(new Date());
                eventPublishMapper.updateByPrimaryKeySelective(e);

                System.out.println("[ORDER-CLOSE][PUBLISH] 发送订单关闭事件成功, id=" + e.getId());
            } catch (Exception ex) {
                // 发送失败，重试次数 +1，状态置 FAIL
                e.setStatus("FAIL");
                Integer oldRetry = e.getRetryCount() == null ? 0 : e.getRetryCount();
                e.setRetryCount(oldRetry + 1);
                e.setUpdateTime(new Date());
                eventPublishMapper.updateByPrimaryKeySelective(e);

                System.out.println("[ORDER-CLOSE][PUBLISH] 发送订单关闭事件失败, id=" + e.getId()
                        + ", error=" + ex.getMessage());
            }
        }
    }
}