package com.example.usermanagement.service;

import com.example.usermanagement.model.User;

import java.util.List;

public interface UserService {
    User register(String username, String password, String email, String nickname);

    User login(String username, String password);

    User getById(Long id);

    User getByUsername(String username);

    User update(Long id, String email, String nickname);

    void deleteById(Long id);

    List<User> getAllUsers();
}