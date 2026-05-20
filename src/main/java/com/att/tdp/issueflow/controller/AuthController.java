package com.att.tdp.issueflow.controller;

import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.UserRepository;
import com.att.tdp.issueflow.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserRepository userRepo;

    public AuthController(AuthService authService, UserRepository userRepo) {
        this.authService = authService;
        this.userRepo = userRepo;
    }

    // POST /auth/login
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        return authService.login(body.get("username"), body.get("password"));
    }

    // POST /auth/logout
    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            authService.logout(authHeader.substring(7));
        }
        return Map.of("message", "Logged out successfully");
    }

    // GET /auth/me
    @GetMapping("/me")
    public Object me(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Unauthorized");
        }
        Map<String, Object> payload = authService.validateToken(authHeader.substring(7));
        Long userId = ((Number) payload.get("sub")).longValue();
        User user = userRepo.findById(userId).orElse(null);
        if (user == null) return null;

        // מחזיר בלי סיסמה
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("email", user.getEmail());
        result.put("fullName", user.getFullName());
        result.put("role", user.getRole());
        return result;
    }
}
