<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>个人信息 · 用户管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <header>
        <div class="container">
            <a href="index.jsp" class="logo">用户管理系统</a>
            <nav>
                <ul>
                    <li><a href="index.jsp">首页</a></li>
                    <li><a href="profile" class="active">个人信息</a></li>
                    <li><a href="users">用户列表</a></li>
                    <li><a href="logout" class="logout-link">退出登录</a></li>
                </ul>
            </nav>
        </div>
    </header>

    <main class="container">
        <div class="profile-container">
            <%
                String success = (String) request.getAttribute("success");
                String error = (String) request.getAttribute("error");
                if (success != null) {
            %>
            <div class="message success"><%= success %></div>
            <% } %>
            <% if (error != null) { %>
            <div class="message error"><%= error %></div>
            <% } %>

            <div class="profile-section">
                <h2>个人信息</h2>
                <div class="profile-info-grid">
                    <div class="profile-info-item">
                        <div class="info-label">用户名</div>
                        <div class="info-value"><%= session.getAttribute("username") %></div>
                    </div>
                    <div class="profile-info-item">
                        <div class="info-label">邮箱</div>
                        <div class="info-value"><%= request.getAttribute("email") %></div>
                    </div>
                    <div class="profile-info-item">
                        <div class="info-label">昵称</div>
                        <div class="info-value"><%= request.getAttribute("nickname") != null ? request.getAttribute("nickname") : "未设置" %></div>
                    </div>
                    <div class="profile-info-item">
                        <div class="info-label">注册时间</div>
                        <div class="info-value"><%= request.getAttribute("createTime") %></div>
                    </div>
                </div>
            </div>

            <div class="profile-section">
                <h3>修改信息</h3>
                <form action="profile" method="post">
                    <input type="hidden" name="action" value="update">
                    <input type="hidden" name="userId" value="<%= request.getAttribute("userId") %>">
                    <div class="form-group">
                        <label for="email">邮箱</label>
                        <input type="email" id="email" name="email" value="<%= request.getAttribute("email") %>" required>
                    </div>
                    <div class="form-group">
                        <label for="nickname">昵称</label>
                        <input type="text" id="nickname" name="nickname" value="<%= request.getAttribute("nickname") != null ? request.getAttribute("nickname") : "" %>">
                    </div>
                    <button type="submit" class="btn">保存修改</button>
                </form>
            </div>

            <div class="profile-section">
                <h3>删除账号</h3>
                <div class="delete-warning">
                    <span class="warning-icon">⚠️</span>
                    <span class="warning-text">
                        <strong>警告：</strong>删除账号后将无法恢复，所有数据将被永久清除，请谨慎操作！
                    </span>
                </div>
                <form action="deleteUser" method="post" onsubmit="return confirm('确定要删除您的账号吗？此操作无法撤销！');">
                    <input type="hidden" name="userId" value="<%= request.getAttribute("userId") %>">
                    <button type="submit" class="btn btn-danger">删除账号</button>
                </form>
            </div>
        </div>
    </main>

    <footer>
        <p>&copy; 2024 用户管理系统 &middot; 基于 B/S 架构</p>
    </footer>
</body>
</html>
