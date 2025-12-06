package com.alibou.websocket.chat;

import lombok.*;

/**
 * 聊天消息实体类
 * 使用Lombok注解简化getter、setter等方法的生成
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatMessage {

    /** 消息类型 */
    private MessageType type;
    
    /** 消息内容 */
    private String content;
    
    /** 发送者 */
    private String sender;

}
