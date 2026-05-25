package com.example.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** RocketMQ 消息体：借阅成功后异步通知 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BorrowMessage implements Serializable {

    private Long userId;
    private Long bookId;
    private String bookTitle;
    private Long recordId;
}
