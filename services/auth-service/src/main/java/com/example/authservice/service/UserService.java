package com.example.authservice.service;

import com.example.authservice.entity.User;
import com.example.authservice.repository.UserRepo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepo userRepo;

    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public Page<User> getAllUsers(int page, int size, String sortBy, String dir) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Direction.fromString(dir), sortBy));
        return userRepo.findAll(pageable);
    }

    public User updateUser(Integer id, User updatedUser) {
        User existing = userRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        List<String> roles = List.of("USER", "TECHNICIAN", "COLLECTOR", "FACILITY", "ADMIN");
        if (!roles.contains(updatedUser.getRole())) {
            throw new RuntimeException("Role must be one of: " + roles);
        }
        existing.setFullName(updatedUser.getFullName());
        existing.setEmail(updatedUser.getEmail());
        existing.setRole(updatedUser.getRole());
        return userRepo.save(existing);
    }

    public void deleteUser(Integer id) {
        userRepo.deleteById(id);
    }
}