package com.example.usermanagement.servlet;

import com.example.usermanagement.service.UserService;
import com.example.usermanagement.service.impl.UserServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class UserListServlet extends HttpServlet {
    private UserService userService = new UserServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        try {
            request.setAttribute("users", userService.getAllUsers());
        } catch (Exception e) {
            request.setAttribute("error", "获取用户列表失败");
        }

        request.getRequestDispatcher("users.jsp").forward(request, response);
    }
}