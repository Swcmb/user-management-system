<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>用户列表 · 用户管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <header>
        <div class="container">
            <a href="index.jsp" class="logo">用户管理系统</a>
            <nav>
                <ul>
                    <li><a href="index.jsp">首页</a></li>
                    <li><a href="profile">个人信息</a></li>
                    <li><a href="users" class="active">用户列表</a></li>
                    <li><a href="logout" class="logout-link">退出登录</a></li>
                </ul>
            </nav>
        </div>
    </header>

    <main class="container">
        <div class="user-list-container">
            <div class="user-list-header">
                <h2>用户列表</h2>
                <span class="user-count">
                    <% if (request.getAttribute("users") != null) {
                        java.util.List<?> users = (java.util.List<?>) request.getAttribute("users"); %>
                        共 <%= users.size() %> 位用户
                    <% } %>
                </span>
            </div>

            <div class="table-wrapper">
                <table class="user-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>用户名</th>
                            <th>邮箱</th>
                            <th>昵称</th>
                            <th>注册时间</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%
                            if (request.getAttribute("users") != null) {
                                java.util.List<com.example.usermanagement.model.User> users =
                                    (java.util.List<com.example.usermanagement.model.User>) request.getAttribute("users");
                                for (com.example.usermanagement.model.User user : users) {
                        %>
                        <tr>
                            <td><%= user.getId() %></td>
                            <td><%= user.getUsername() %></td>
                            <td><%= user.getEmail() %></td>
                            <td><%= user.getNickname() != null ? user.getNickname() : "未设置" %></td>
                            <td><%= user.getCreateTime() %></td>
                        </tr>
                        <% } } else { %>
                        <tr>
                            <td colspan="5">
                                <div class="empty-state">
                                    <div class="empty-icon">📭</div>
                                    <p>暂无用户数据</p>
                                </div>
                            </td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>

    <footer>
        <p>&copy; 2024 用户管理系统 &middot; 基于 B/S 架构</p>
    </footer>
</body>
</html>
