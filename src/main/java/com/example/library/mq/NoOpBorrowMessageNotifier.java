package com.example.library.mq;

import com.example.library.dto.BorrowMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "app.mq.enabled", havingValue = "false")
public class NoOpBorrowMessageNotifier implements BorrowMessageNotifier {

    @Override
    public void send(BorrowMessage message) {
        log.info("[MQ 已关闭] 跳过发送借阅通知: {}", message);
    }
}
