package com.example.library.mq;

import com.example.library.dto.BorrowMessage;

/**
 * 借阅通知发送抽象，便于在无 RocketMQ 环境下启动应用
 */
public interface BorrowMessageNotifier {

    void send(BorrowMessage message);
}
