package com.alibou.websocket.auth;

import com.alibou.websocket.config.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        // 在实际应用中，这里应该包含密码验证等逻辑
        // 为了简化示例，我们假设任何非空用户名都是有效的
        
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        String token = jwtUtil.generateToken(request.getUsername());
        
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("username", request.getUsername());
        
        return ResponseEntity.ok(response);
    }
    
    public static class LoginRequest {
        private String username;
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
    }
}