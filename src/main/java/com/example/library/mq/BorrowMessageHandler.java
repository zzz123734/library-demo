package com.example.library.mq;

import com.example.library.dto.BorrowMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 借阅消息业务处理（与 MQ 拉取方式解耦）
 */
@Slf4j
@Component
public class BorrowMessageHandler {

    public void handle(BorrowMessage message) {
        if (message == null) {
            log.warn("[MQ Consumer] 收到空消息，已忽略");
            return;
        }
        log.info("[MQ Consumer] 处理借阅通知 → 用户 {} 成功借阅《{}》，记录ID={}",
                message.getUserId(), message.getBookTitle(), message.getRecordId());
    }
}
