package com.example.usermanagement.dao;

import com.example.usermanagement.model.User;

import java.util.List;

public interface UserDAO {
    User findById(Long id);

    User findByUsername(String username);

    User findByEmail(String email);

    int insert(User user);

    int update(User user);

    int deleteById(Long id);

    List<User> findAll();
}