package com.alibou.websocket.chat;

import lombok.*;

/**
 * 私聊消息实体类
 * 用于表示点对点通信的消息
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PrivateChatMessage {

    /**
     * 消息类型
     */
    private MessageType type;

    /**
     * 消息内容
     */
    private String content;

    /**
     * 发送者
     */
    private String sender;

    /**
     * 接收者
     */
    private String recipient;
}