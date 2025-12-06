package com.alibou.websocket.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;

import java.util.List;

/**
 * WebSocket身份验证拦截器
 * 用于拦截WebSocket连接请求并验证JWT token
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class AuthChannelInterceptor implements ChannelInterceptor {

    /**
     * JWT工具类实例，用于token的生成和验证
     */
    private final JwtUtil jwtUtil;

    /**
     * 在消息发送前进行拦截处理
     * 主要用于验证CONNECT命令中的token
     *
     * @param message 要发送的消息
     * @param channel 消息通道
     * @return 处理后的消息
     * @throws RuntimeException 当token验证失败或缺失时抛出异常
     */
    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        // 获取STOMP头部访问器
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        // 只处理CONNECT命令
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            // 从头部获取Authorization字段
            List<String> authorization = accessor.getNativeHeader("Authorization");
            // 检查是否存在Authorization头部
            if (authorization == null || authorization.isEmpty()) {
                throw new RuntimeException("Missing Authorization header");
            }

            // 提取token（去除Bearer前缀）
            String token = authorization.get(0).replace("Bearer ", "");
            // 验证token是否有效
            if (!jwtUtil.validateToken(token)) {
                throw new RuntimeException("Invalid token");
            }

            // 从token中提取用户名并设置到访问器中
            String username = jwtUtil.getUsernameFromToken(token);
            accessor.setUser(() -> username);
            log.info("User connected: {}", username);
        }

        return message;
    }
}