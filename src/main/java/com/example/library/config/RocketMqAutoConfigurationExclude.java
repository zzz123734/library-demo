package com.example.library.config;

import org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * 当 app.mq.enabled=false 时排除 RocketMQ 自动配置，避免因无法连接 NameServer 导致应用启动失败。
 * 与 application-local.yml 中的 spring.autoconfigure.exclude 形成互补：
 * - 本类：运行时根据 app.mq.enabled 属性动态排除（适用于任意 profile）
 * - application-local.yml：适用于特定 profile 场景下直接覆盖配置
 */
@Configuration
@ConditionalOnProperty(name = "app.mq.enabled", havingValue = "false")
@EnableAutoConfiguration(exclude = RocketMQAutoConfiguration.class)
public class RocketMqAutoConfigurationExclude {
}