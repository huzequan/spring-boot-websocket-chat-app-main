package com.alibou.websocket.config;

import com.alibou.websocket.chat.ChatMessage;
import com.alibou.websocket.chat.MessageType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket事件监听器
 * 监听WebSocket会话断开事件，处理用户离线逻辑
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketEventListener {

    /**
     * 用于发送消息的操作模板
     */
    private final SimpMessageSendingOperations messagingTemplate;
    
    /**
     * 在线用户集合
     * 使用ConcurrentHashMap保证线程安全
     */
    public static final Map<String, String> onlineUsers = new ConcurrentHashMap<>();

    // /**
    //  * 处理WebSocket连接建立事件
    //  * 当用户连接时，将其添加到在线用户列表中
    //  *
    //  * @param event 会话连接事件
    //  */
    // @EventListener
    // public void handleWebSocketConnectListener(SessionConnectEvent event) {
    //     // 注意：连接事件中通常还无法获取用户名，因为握手尚未完成
    //     // 用户名通常在后续的STOMP CONNECT帧中提供
    // }

    /**
     * 处理WebSocket断开连接事件
     * 当用户断开连接时，向其他用户广播用户离开的消息
     *
     * @param event 会话断开事件
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = (String) headerAccessor.getSessionAttributes().get("username");
        if (username != null) {
            log.info("用户断开连接: {}", username);
            
            // 从在线用户列表中移除用户
            onlineUsers.remove(username);
            
            // 构建用户离开消息
            var chatMessage = ChatMessage.builder()
                    .type(MessageType.LEAVE)
                    .sender(username)
                    .build();
            // 广播用户离开消息
            messagingTemplate.convertAndSend("/topic/public", chatMessage);
        }
    }
    
    /**
     * 获取在线用户列表
     *
     * @return 在线用户映射
     */
    public static Map<String, String> getOnlineUsers() {
        return onlineUsers;
    }
}