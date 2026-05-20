package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AuthService {

    private final UserRepository userRepo;
    // deny-list for invalidated tokens (in production would use Redis or similar)
    private final Set<String> denyList = new HashSet<>();

    public AuthService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    // TODO: in production, use a proper JWT library (jjwt or spring-security-oauth2)
    // For this assignment, using simple base64 encoding with expiration
    public Map<String, Object> login(String username, String password) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid username or password");
        }

        // יוצר token פשוט (base64 encoded JSON)
        String payload = String.format(
                "{\"sub\":%d,\"username\":\"%s\",\"role\":\"%s\",\"exp\":%d}",
                user.getId(), user.getUsername(), user.getRole(), System.currentTimeMillis() + 3600000
        );
        String token = Base64.getEncoder().encodeToString(payload.getBytes());

        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", token);
        response.put("tokenType", "Bearer");
        response.put("expiresIn", 3600);
        return response;
    }

    // Logout — מוסיף token ל-deny-list
    public void logout(String token) {
        denyList.add(token);
    }

    // מוודא token תקין ומחזיר payload
    public Map<String, Object> validateToken(String token) {
        if (denyList.contains(token)) {
            throw new RuntimeException("Token has been invalidated");
        }

        try {
            String json = new String(Base64.getDecoder().decode(token));
            // פרסור פשוט של ה-JSON
            long exp = Long.parseLong(json.split("\"exp\":")[1].split("}")[0]);
            if (exp < System.currentTimeMillis()) {
                throw new RuntimeException("Token expired");
            }

            long sub = Long.parseLong(json.split("\"sub\":")[1].split(",")[0]);
            String username = json.split("\"username\":\"")[1].split("\"")[0];
            String role = json.split("\"role\":\"")[1].split("\"")[0];

            Map<String, Object> payload = new HashMap<>();
            payload.put("sub", sub);
            payload.put("username", username);
            payload.put("role", role);
            return payload;
        } catch (Exception e) {
            throw new RuntimeException("Invalid token");
        }
    }
}
