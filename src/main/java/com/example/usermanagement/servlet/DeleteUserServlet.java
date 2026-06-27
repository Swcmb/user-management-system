package com.example.usermanagement.servlet;

import com.example.usermanagement.service.UserService;
import com.example.usermanagement.service.impl.UserServiceImpl;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

public class DeleteUserServlet extends HttpServlet {
    private UserService userService = new UserServiceImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        Long userId = Long.parseLong(request.getParameter("userId"));

        try {
            userService.deleteById(userId);
            session.invalidate();
            response.sendRedirect("login.jsp");
        } catch (IllegalArgumentException e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("profile").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("error", "删除失败，请稍后重试");
            request.getRequestDispatcher("profile").forward(request, response);
        }
    }
}