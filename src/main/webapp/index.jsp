<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>首页 · 用户管理系统</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
    <header>
        <div class="container">
            <a href="index.jsp" class="logo">用户管理系统</a>
            <nav>
                <ul>
                    <li><a href="index.jsp" class="active">首页</a></li>
                    <li><a href="profile">个人信息</a></li>
                    <li><a href="users">用户列表</a></li>
                    <li><a href="logout" class="logout-link">退出登录</a></li>
                </ul>
            </nav>
        </div>
    </header>

    <main class="container">
        <div class="home-content">
            <h1 class="greeting">欢迎, <%= session.getAttribute("username") %></h1>
            <p class="subtitle">您已成功登录用户管理系统</p>

            <div class="action-cards">
                <a href="profile" class="action-card">
                    <div class="card-icon">👤</div>
                    <h3>个人信息</h3>
                    <p>查看和编辑您的个人资料，包括昵称、邮箱等信息</p>
                </a>
                <a href="users" class="action-card">
                    <div class="card-icon">📋</div>
                    <h3>用户列表</h3>
                    <p>浏览所有注册用户，查看用户基本信息</p>
                </a>
            </div>
        </div>
    </main>

    <footer>
        <p>&copy; 2024 用户管理系统 &middot; 基于 B/S 架构</p>
    </footer>
</body>
</html>
