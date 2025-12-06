package com.alibou.websocket.chat;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * 私聊消息控制器
 * 处理点对点通信的消息发送
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class PrivateChatController {

    /**
     * Spring WebSocket消息模板
     * 用于向特定用户发送消息
     */
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * 处理私聊消息的发送
     * 接收来自"/app/chat.sendPrivateMessage"的消息，并将其发送给指定的接收者
     *
     * @param message 私聊消息对象，包含发送者、接收者和消息内容
     */
    @MessageMapping("/chat.sendPrivateMessage")
    public void sendPrivateMessage(@Payload PrivateChatMessage message) {
        log.info("发送私聊消息: {} 从 {} 到 {}", message.getContent(), message.getSender(), message.getRecipient());
        
        // 向发送者发送确认消息
        messagingTemplate.convertAndSendToUser(
                message.getSender(),
                "/queue/messages",
                PrivateChatMessage.builder()
                        .type(MessageType.PRIVATE)
                        .content(message.getContent())
                        .sender(message.getSender())
                        .recipient(message.getRecipient())
                        .build()
        );

        // 向接收者发送私聊消息
        messagingTemplate.convertAndSendToUser(
                message.getRecipient(),
                "/queue/messages",
                PrivateChatMessage.builder()
                        .type(MessageType.PRIVATE)
                        .content(message.getContent())
                        .sender(message.getSender())
                        .recipient(message.getRecipient())
                        .build()
        );
    }
}