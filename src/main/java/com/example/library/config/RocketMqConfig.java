package com.example.library.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * RocketMQ 启动时打印连接信息，便于排查
 */
@Slf4j
@Configuration
@ConditionalOnProperty(name = "app.mq.enabled", havingValue = "true", matchIfMissing = true)
public class RocketMqConfig {

    @Value("${rocketmq.name-server}")
    private String nameServer;

    @Value("${app.mq.borrow-topic}")
    private String borrowTopic;

    @Value("${app.mq.borrow-consumer-group}")
    private String consumerGroup;

    @PostConstruct
    public void logConfig() {
        log.info("[RocketMQ] NameServer={} Topic={} ConsumerGroup={}",
                nameServer, borrowTopic, consumerGroup);
        log.info("[RocketMQ] 若出现 connect to null failed：请在 Broker 配置 brokerIP1=127.0.0.1 并创建 Topic");
    }
}
