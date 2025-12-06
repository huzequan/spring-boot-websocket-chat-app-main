package com.alibou.websocket.chat;

import com.alibou.websocket.config.WebSocketEventListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.util.Map;

/**
 * 聊天控制器
 * 处理聊天消息的发送和用户加入
 */
@Controller
@Slf4j
public class ChatController {

    /**
     * 发送聊天消息
     * 接收来自"/app/chat.sendMessage"的消息，并将其广播到"/topic/public"
     *
     * @param chatMessage 要发送的聊天消息
     * @return 聊天消息对象
     */
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(
            @Payload ChatMessage chatMessage
    ) {
        return chatMessage;
    }

    /**
     * 添加新用户
     * 接收来自"/app/chat.addUser"的消息，将用户名存储在会话属性中，并广播到"/topic/public"
     *
     * @param chatMessage 包含用户名的聊天消息
     * @param headerAccessor 用于访问WebSocket会话属性
     * @return 聊天消息对象
     */
    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(
            @Payload ChatMessage chatMessage,
            SimpMessageHeaderAccessor headerAccessor
    ) {
        // 将用户名添加到WebSocket会话属性中
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        
        // 将用户添加到在线用户列表
        WebSocketEventListener.getOnlineUsers().put(chatMessage.getSender(), chatMessage.getSender());
        log.info("用户加入聊天: {}", chatMessage.getSender());
        
        return chatMessage;
    }
    
    /**
     * 获取在线用户列表
     * 该方法用于响应用户请求，在线用户列表的实时更新通过WebSocket事件处理
     *
     * @return 当前在线用户列表
     */
    @MessageMapping("/chat.getOnlineUsers")
    @SendTo("/topic/onlineUsers")
    public Map<String, String> getOnlineUsers() {
        return WebSocketEventListener.getOnlineUsers();
    }
}