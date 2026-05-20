package com.att.tdp.issueflow.repository;

import com.att.tdp.issueflow.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Spring Data JPA generates all SQL automatically from method names
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
