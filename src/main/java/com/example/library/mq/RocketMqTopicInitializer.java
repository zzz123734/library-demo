package com.example.library.mq;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.tools.admin.DefaultMQAdminExt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 应用启动后尝试创建 Topic（Broker 已注册时生效）
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.mq.enabled", havingValue = "true", matchIfMissing = true)
public class RocketMqTopicInitializer {

    /** RocketMQ 默认 Topic 路由 Key，配合 Broker 的 autoCreateTopicEnable 使用 */
    private static final String DEFAULT_TOPIC_KEY = "TBW102";

    @Value("${rocketmq.name-server}")
    private String nameServer;

    @Value("${app.mq.borrow-topic}")
    private String topic;

    @Order(10)
    @EventListener(ApplicationReadyEvent.class)
    public void initTopic() {
        DefaultMQAdminExt admin = null;
        try {
            admin = new DefaultMQAdminExt();
            admin.setNamesrvAddr(nameServer);
            admin.start();
            admin.createTopic(DEFAULT_TOPIC_KEY, topic,4,null);
            log.info("[RocketMQ] Topic「{}」已创建/更新", topic);
        } catch (Throwable t) {
            // 捕获 Throwable，避免 IDE 编译残留或 MQ 异常导致应用启动后崩溃
            log.warn("[RocketMQ] Topic 初始化失败（不影响 Web 服务）: {}", t.getMessage());
        } finally {
            if (admin != null) {
                admin.shutdown();
            }
        }
    }
}
