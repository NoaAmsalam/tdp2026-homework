package com.att.tdp.issueflow.service;

import com.att.tdp.issueflow.dto.CreateUserRequest;
import com.att.tdp.issueflow.dto.UpdateUserRequest;
import com.att.tdp.issueflow.model.User;
import com.att.tdp.issueflow.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepo, AuditLogService auditLogService) {
        this.userRepo = userRepo;
        this.auditLogService = auditLogService;
    }

    public List<User> findAll() {
        return userRepo.findAll();
    }

    public User findById(Long id) {
        return userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User with id " + id + " not found"));
    }

    public User create(CreateUserRequest req) {
        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setFullName(req.getFullName());
        user.setPassword(req.getPassword());
        user.setRole(req.getRole());
        User saved = userRepo.save(user);
        auditLogService.log("CREATE", "USER", saved.getId(), saved.getId(), "USER");
        return saved;
    }

    public User update(Long id, UpdateUserRequest req) {
        User user = findById(id);
        if (req.getFullName() != null) user.setFullName(req.getFullName());
        if (req.getRole() != null) user.setRole(req.getRole());
        User saved = userRepo.save(user);
        auditLogService.log("UPDATE", "USER", saved.getId(), saved.getId(), "USER");
        return saved;
    }

    public void delete(Long id) {
        User user = findById(id);
        userRepo.delete(user);
        auditLogService.log("DELETE", "USER", id, id, "USER");
    }
}
