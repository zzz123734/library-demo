package com.example.library.mq;

import com.example.library.dto.BorrowMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.mq.enabled", havingValue = "true", matchIfMissing = true)
public class RocketMqBorrowMessageNotifier implements BorrowMessageNotifier {

    private final RocketMQTemplate rocketMQTemplate;

    @Value("${app.mq.borrow-topic}")
    private String borrowTopic;

    @Override
    public void send(BorrowMessage message) {
        try {
            rocketMQTemplate.syncSend(borrowTopic, MessageBuilder.withPayload(message).build());
            log.info("[MQ Producer] 已发送借阅通知 topic={} payload={}", borrowTopic, message);
        } catch (Exception e) {
            // 事务已提交，MQ 失败仅记录日志，不影响借阅结果
            log.error("[MQ Producer] 发送失败（借阅已成功）topic={} payload={}", borrowTopic, message, e);
        }
    }
}
