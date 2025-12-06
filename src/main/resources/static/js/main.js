'use strict';

// 获取页面元素
var usernamePage = document.querySelector('#username-page');           // 用户名输入页面
var chatPage = document.querySelector('#chat-page');                   // 聊天页面
var usernameForm = document.querySelector('#usernameForm');            // 用户名表单
var messageForm = document.querySelector('#messageForm');              // 消息发送表单
var messageInput = document.querySelector('#message');                 // 消息输入框
var messageArea = document.querySelector('#messageArea');              // 消息显示区域
var connectingElement = document.querySelector('.connecting');         // 连接状态提示元素
var onlineUserList = document.querySelector('#onlineUserList');        // 在线用户列表
var privateMessageForm = document.querySelector('#privateMessageForm'); // 私聊消息表单
var privateMessageInput = document.querySelector('#privateMessage');    // 私聊消息输入框
var recipientSelect = document.querySelector('#recipient');             // 接收者选择框

// Token变量
var token = null;

// WebSocket变量
var stompClient = null;   // STOMP客户端
var username = null;      // 当前用户名

// 用户头像颜色数组
var colors = [
    '#2196F3', '#32c787', '#00BCD4', '#ff5652',
    '#ffc107', '#ff85af', '#FF9800', '#39bbb0'
];

/**
 * 连接到WebSocket服务器
 * @param event 表单提交事件
 */
function connect(event) {
    // 获取输入的用户名并去除首尾空格
    username = document.querySelector('#name').value.trim();

    if(username) {
        // 隐藏用户名输入页面，显示聊天页面
        usernamePage.classList.add('hidden');
        chatPage.classList.remove('hidden');

        // 获取token
        fetch('/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({username: username})
        })
        .then(response => response.json())
        .then(data => {
            token = data.token;
            
            // 创建SockJS连接并初始化STOMP客户端
            var socket = new SockJS('/ws');
            stompClient = Stomp.over(socket);

            // 连接到服务器，传递token
            stompClient.connect({Authorization: 'Bearer ' + token}, onConnected, onError);
        })
        .catch(error => {
            console.error('获取token失败:', error);
            connectingElement.textContent = '认证失败，请重试!';
            connectingElement.style.color = 'red';
        });
    }
    // 阻止表单默认提交行为
    event.preventDefault();
}


/**
 * 连接成功回调函数
 */
function onConnected() {
    // 订阅公共主题，接收所有聊天消息
    stompClient.subscribe('/topic/public', onMessageReceived);
    
    // 订阅在线用户列表更新
    stompClient.subscribe('/topic/onlineUsers', onOnlineUsersReceived);
    
    // 订阅私聊消息
    stompClient.subscribe('/user/queue/messages', onPrivateMessageReceived);

    // 向服务器发送用户加入消息
    stompClient.send("/app/chat.addUser",
        {},
        JSON.stringify({sender: username, type: 'JOIN'})
    )
    
    // 请求获取当前在线用户列表
    stompClient.send("/app/chat.getOnlineUsers", {}, {});

    // 隐藏连接提示
    connectingElement.classList.add('hidden');
}


/**
 * 连接错误回调函数
 * @param error 错误信息
 */
function onError(error) {
    connectingElement.textContent = '无法连接到WebSocket服务器，请刷新页面重试！';
    connectingElement.style.color = 'red';
}


/**
 * 发送聊天消息
 * @param event 表单提交事件
 */
function sendMessage(event) {
    // 获取消息内容并去除首尾空格
    var messageContent = messageInput.value.trim();
    if(messageContent && stompClient) {
        // 构造聊天消息对象
        var chatMessage = {
            sender: username,          // 发送者
            content: messageInput.value,  // 消息内容
            type: 'CHAT'               // 消息类型
        };
        // 发送消息到服务器
        stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(chatMessage));
        // 清空消息输入框
        messageInput.value = '';
    }
    // 阻止表单默认提交行为
    event.preventDefault();
}


/**
 * 发送私聊消息
 * @param event 表单提交事件
 */
function sendPrivateMessage(event) {
    // 获取消息内容和接收者并去除首尾空格
    var messageContent = privateMessageInput.value.trim();
    var recipient = recipientSelect.value;
    
    if(messageContent && recipient && stompClient) {
        // 构造私聊消息对象
        var privateMessage = {
            sender: username,           // 发送者
            recipient: recipient,       // 接收者
            content: messageContent,    // 消息内容
            type: 'PRIVATE'             // 消息类型
        };
        
        // 发送私聊消息到服务器
        stompClient.send("/app/chat.sendPrivateMessage", {}, JSON.stringify(privateMessage));
        // 清空私聊消息输入框
        privateMessageInput.value = '';
    }
    // 阻止表单默认提交行为
    event.preventDefault();
}


/**
 * 接收消息回调函数
 * @param payload 消息负载
 */
function onMessageReceived(payload) {
    // 解析收到的消息
    var message = JSON.parse(payload.body);

    // 创建新的消息元素
    var messageElement = document.createElement('li');

    if(message.type === 'JOIN') {
        // 用户加入消息
        messageElement.classList.add('event-message');
        message.content = message.sender + ' 加入了聊天！';
    } else if (message.type === 'LEAVE') {
        // 用户离开消息
        messageElement.classList.add('event-message');
        message.content = message.sender + ' 离开了聊天！';
    } else {
        // 普通聊天消息
        messageElement.classList.add('chat-message');

        // 创建用户头像元素
        var avatarElement = document.createElement('i');
        var avatarText = document.createTextNode(message.sender[0]);  // 取用户名的第一个字符作为头像文本
        avatarElement.appendChild(avatarText);
        avatarElement.style['background-color'] = getAvatarColor(message.sender);  // 设置头像背景色

        messageElement.appendChild(avatarElement);

        // 创建用户名元素
        var usernameElement = document.createElement('span');
        var usernameText = document.createTextNode(message.sender);
        usernameElement.appendChild(usernameText);
        messageElement.appendChild(usernameElement);
    }

    // 创建消息内容元素
    var textElement = document.createElement('p');
    var messageText = document.createTextNode(message.content);
    textElement.appendChild(messageText);

    messageElement.appendChild(textElement);

    // 将消息元素添加到消息区域
    messageArea.appendChild(messageElement);
    // 滚动到消息底部
    messageArea.scrollTop = messageArea.scrollHeight;
}


/**
 * 接收私聊消息回调函数
 * @param payload 消息负载
 */
function onPrivateMessageReceived(payload) {
    // 解析收到的私聊消息
    var message = JSON.parse(payload.body);

    // 创建新的私聊消息元素
    var messageElement = document.createElement('li');
    messageElement.classList.add('private-message');

    // 创建发送者元素
    var senderElement = document.createElement('span');
    senderElement.classList.add('sender');
    var senderText = document.createTextNode('[私聊] ' + message.sender + ': ');
    senderElement.appendChild(senderText);
    messageElement.appendChild(senderElement);

    // 创建消息内容元素
    var textElement = document.createElement('p');
    var messageText = document.createTextNode(message.content);
    textElement.appendChild(messageText);
    messageElement.appendChild(textElement);

    // 将私聊消息元素添加到消息区域
    messageArea.appendChild(messageElement);
    // 滚动到消息底部
    messageArea.scrollTop = messageArea.scrollHeight;
}


/**
 * 接收在线用户列表更新回调函数
 * @param payload 在线用户列表数据
 */
function onOnlineUsersReceived(payload) {
    // 解析在线用户列表
    var onlineUsers = JSON.parse(payload.body);
    
    // 清空现有在线用户列表
    onlineUserList.innerHTML = '';
    
    // 填充在线用户列表
    for (var user in onlineUsers) {
        if (onlineUsers.hasOwnProperty(user)) {
            // 添加到在线用户显示列表
            var userElement = document.createElement('li');
            userElement.textContent = user;
            onlineUserList.appendChild(userElement);
            
            // 如果不是当前用户，则添加到私聊接收者下拉列表
            if (user !== username) {
                var option = document.createElement('option');
                option.value = user;
                option.textContent = user;
                recipientSelect.appendChild(option);
            }
        }
    }
    
    // 显示私聊表单（如果有其他在线用户）
    if (Object.keys(onlineUsers).length > 1) {
        privateMessageForm.classList.remove('hidden');
    } else {
        privateMessageForm.classList.add('hidden');
    }
}


/**
 * 根据用户名获取头像颜色
 * @param messageSender 用户名
 * @returns {string} 颜色值
 */
function getAvatarColor(messageSender) {
    var hash = 0;
    // 计算用户名的哈希值
    for (var i = 0; i < messageSender.length; i++) {
        hash = 31 * hash + messageSender.charCodeAt(i);
    }
    // 根据哈希值取模获取颜色索引
    var index = Math.abs(hash % colors.length);
    return colors[index];
}

// 绑定事件监听器
usernameForm.addEventListener('submit', connect, true)              // 用户名表单提交事件
messageForm.addEventListener('submit', sendMessage, true)           // 消息表单提交事件
privateMessageForm.addEventListener('submit', sendPrivateMessage, true) // 私聊消息表单提交事件