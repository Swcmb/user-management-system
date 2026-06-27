package com.example.usermanagement.servlet;

import com.example.usermanagement.model.User;
import com.example.usermanagement.service.UserService;
import com.example.usermanagement.service.impl.UserServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.text.SimpleDateFormat;

public class ProfileServlet extends HttpServlet {
    private UserService userService = new UserServiceImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Long userId = (Long) session.getAttribute("userId");
        try {
            User user = userService.getById(userId);
            if (user != null) {
                request.setAttribute("userId", user.getId());
                request.setAttribute("email", user.getEmail());
                request.setAttribute("nickname", user.getNickname());
                if (user.getCreateTime() != null) {
                    request.setAttribute("createTime", 
                        new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(user.getCreateTime()));
                }
            }
            request.getRequestDispatcher("profile.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "获取用户信息失败");
            request.getRequestDispatcher("profile.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String action = request.getParameter("action");
        if ("update".equals(action)) {
            Long userId = Long.parseLong(request.getParameter("userId"));
            String email = request.getParameter("email");
            String nickname = request.getParameter("nickname");

            try {
                userService.update(userId, email, nickname);
                request.setAttribute("success", "信息修改成功");
            } catch (IllegalArgumentException e) {
                request.setAttribute("error", e.getMessage());
            } catch (Exception e) {
                request.setAttribute("error", "修改失败，请稍后重试");
            }
        }

        doGet(request, response);
    }
}