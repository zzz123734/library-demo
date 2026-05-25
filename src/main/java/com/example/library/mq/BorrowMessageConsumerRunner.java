package com.example.library.mq;

import com.example.library.dto.BorrowMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 手动启动 Consumer，避免 @RocketMQMessageListener 在 Broker/Topic 未就绪时导致整个应用启动失败
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.mq.enabled", havingValue = "true", matchIfMissing = true)
public class BorrowMessageConsumerRunner {

    private final BorrowMessageHandler borrowMessageHandler;
    private final ObjectMapper objectMapper;

    @Value("${rocketmq.name-server}")
    private String nameServer;

    @Value("${app.mq.borrow-topic}")
    private String topic;

    @Value("${app.mq.borrow-consumer-group}")
    private String consumerGroup;

    private DefaultMQPushConsumer consumer;

    @Order(20)
    @EventListener(ApplicationReadyEvent.class)
    public void startConsumer() {
        try {
            consumer = new DefaultMQPushConsumer(consumerGroup);
            consumer.setNamesrvAddr(nameServer);
            consumer.subscribe(topic, "*");
            consumer.registerMessageListener((MessageListenerConcurrently) (msgs, context) -> {
                for (MessageExt ext : msgs) {
                    try {
                        BorrowMessage message = objectMapper.readValue(ext.getBody(), BorrowMessage.class);
                        borrowMessageHandler.handle(message);
                    } catch (Exception e) {
                        log.error("[MQ Consumer] 消息处理失败，稍后重试", e);
                        return ConsumeConcurrentlyStatus.RECONSUME_LATER;
                    }
                }
                return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
            });
            consumer.start();
            log.info("[MQ Consumer] 已启动 nameServer={} topic={} group={}", nameServer, topic, consumerGroup);
        } catch (Exception e) {
            log.error("[MQ Consumer] 启动失败，Web 服务仍可用。请确认 Broker 已启动且 brokerIP1=127.0.0.1，" +
                    "并执行 scripts/create-topic.bat 创建 Topic。原因: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void shutdown() {
        if (consumer != null) {
            consumer.shutdown();
            log.info("[MQ Consumer] 已关闭");
        }
    }
}
