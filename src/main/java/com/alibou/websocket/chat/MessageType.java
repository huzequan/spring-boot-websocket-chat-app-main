package com.alibou.websocket.chat;

/**
 * 消息类型枚举
 * 定义聊天应用中可能的消息类型
 */
public enum MessageType {

    /** 聊天消息 */
    CHAT,
    /** 用户加入消息 */
    JOIN,
    /** 用户离开消息 */
    LEAVE,
    /** 私聊消息 */
    PRIVATE
}