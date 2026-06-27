package com.example.usermanagement.service.impl;

import com.example.usermanagement.dao.UserDAO;
import com.example.usermanagement.dao.impl.UserDAOImpl;
import com.example.usermanagement.model.User;
import com.example.usermanagement.service.UserService;
import com.example.usermanagement.util.PasswordUtil;

import java.util.List;

public class UserServiceImpl implements UserService {
    private UserDAO userDAO = new UserDAOImpl();

    @Override
    public User register(String username, String password, String email, String nickname) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("密码长度至少为6位");
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("邮箱格式不正确");
        }

        if (userDAO.findByUsername(username) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        if (userDAO.findByEmail(email) != null) {
            throw new IllegalArgumentException("邮箱已被注册");
        }

        String salt = PasswordUtil.generateSalt();
        String encryptedPassword = PasswordUtil.encryptPassword(password, salt);

        User user = new User();
        user.setUsername(username);
        user.setPassword(encryptedPassword);
        user.setSalt(salt);
        user.setEmail(email);
        user.setNickname(nickname);

        userDAO.insert(user);
        return user;
    }

    @Override
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        User user = userDAO.findByUsername(username);
        if (user == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        if (!PasswordUtil.verifyPassword(password, user.getPassword(), user.getSalt())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        return user;
    }

    @Override
    public User getById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID无效");
        }
        return userDAO.findById(id);
    }

    @Override
    public User getByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        return userDAO.findByUsername(username);
    }

    @Override
    public User update(Long id, String email, String nickname) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID无效");
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("邮箱格式不正确");
        }

        User user = userDAO.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        User existingUser = userDAO.findByEmail(email);
        if (existingUser != null && !existingUser.getId().equals(id)) {
            throw new IllegalArgumentException("邮箱已被使用");
        }

        user.setEmail(email);
        user.setNickname(nickname);
        userDAO.update(user);

        return userDAO.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID无效");
        }

        User user = userDAO.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }

        userDAO.deleteById(id);
    }

    @Override
    public List<User> getAllUsers() {
        return userDAO.findAll();
    }
}