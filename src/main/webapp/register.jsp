<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>注册 · 用户管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <div class="form-container">
        <div class="form-header">
            <div class="icon">🚀</div>
            <h2>创建账号</h2>
            <p>加入我们，开始使用</p>
        </div>

        <form action="register" method="post">
            <div class="form-group">
                <label for="username">用户名</label>
                <input type="text" id="username" name="username" required placeholder="请输入用户名">
            </div>
            <div class="form-group">
                <label for="password">密码</label>
                <input type="password" id="password" name="password" required placeholder="至少6位">
            </div>
            <div class="form-group">
                <label for="email">邮箱</label>
                <input type="email" id="email" name="email" required placeholder="请输入邮箱">
            </div>
            <div class="form-group">
                <label for="nickname">昵称（可选）</label>
                <input type="text" id="nickname" name="nickname" placeholder="请输入昵称">
            </div>
            <button type="submit" class="btn">注册</button>
        </form>

        <div class="form-footer">
            已有账号？<a href="login.jsp">立即登录</a>
        </div>

        <%
            String error = (String) request.getAttribute("error");
            if (error != null) {
        %>
        <div class="message error"><%= error %></div>
        <% } %>
    </div>
</body>
</html>
