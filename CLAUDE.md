# CLAUDE.md

## 项目概述

基于 Java Servlet + JSP + MySQL 的 B/S 架构用户管理系统，支持用户注册、登录、个人资料管理及管理员用户列表查看与删除。

## 技术栈

| 层次 | 技术 | 版本 |
|:---|:---|:---|
| 后端语言 | Java | 1.8 (JDK 8) |
| Web 框架 | Servlet + JSP | Servlet API 4.0.1 |
| 数据库 | MySQL | 8.0 |
| JDBC 驱动 | mysql-connector-java | 8.0.28 |
| 构建工具 | Maven | 3.x |
| 应用服务器 | Tomcat | 9.0.56 (maven plugin: tomcat7) |
| 容器化 | Docker + Docker Compose | - |
| 密码加密 | MD5 + Salt (自实现) | - |

## 目录结构

```
qz/
├── pom.xml                          # Maven 构建配置
├── Dockerfile                       # Tomcat 9 + JDK 8 镜像
├── docker-compose.yml               # MySQL 8 + Web 双容器编排
├── sql/
│   └── init.sql                     # 数据库初始化脚本（DDL）
├── src/
│   └── main/
│       ├── java/com/example/usermanagement/
│       │   ├── model/
│       │   │   └── User.java            # 用户实体类（POJO）
│       │   ├── dao/
│       │   │   ├── UserDAO.java         # 数据访问接口
│       │   │   └── impl/
│       │   │       └── UserDAOImpl.java # JDBC 实现，PreparedStatement 防注入
│       │   ├── service/
│       │   │   ├── UserService.java     # 业务逻辑接口
│       │   │   └── impl/
│       │   │       └── UserServiceImpl.java # 注册/登录/更新/删除校验
│       │   ├── servlet/
│       │   │   ├── LoginServlet.java    # POST /login
│       │   │   ├── RegisterServlet.java # POST /register
│       │   │   ├── LogoutServlet.java   # GET  /logout
│       │   │   ├── ProfileServlet.java  # GET|POST /profile
│       │   │   ├── UserListServlet.java # GET  /users
│       │   │   └── DeleteUserServlet.java # POST /deleteUser
│       │   ├── filter/
│       │   │   └── CharacterEncodingFilter.java # 全局 UTF-8 编码过滤器
│       │   └── util/
│       │       ├── DBUtil.java          # JDBC 连接工具（支持环境变量覆盖）
│       │       └── PasswordUtil.java    # MD5+盐值密码工具
│       ├── resources/
│       │   └── jdbc.properties          # 本地数据库连接配置
│       └── webapp/
│           ├── WEB-INF/web.xml         # Servlet/Filter 映射与会话配置
│           ├── index.jsp                # 首页（需登录）
│           ├── login.jsp                # 登录页
│           ├── register.jsp             # 注册页
│           ├── profile.jsp              # 个人资料页
│           └── users.jsp                # 用户列表页（管理员）
├── target/                             # Maven 构建输出
│   └── user-management.war             # 可部署 WAR 包
└── 课程设计报告.md                       # 课程设计文档
```

## 构建/运行/测试命令

### 本地开发（需本地 MySQL）

```bash
# 构建 WAR 包
mvn clean package

# 使用 Maven 内嵌 Tomcat 运行（端口 8080）
mvn tomcat7:run
```

### Docker 一键部署

```bash
# 构建并启动 MySQL + Web 容器
docker-compose up -d

# 查看日志
docker-compose logs -f web

# 停止并清理
docker-compose down -v
```

### 数据库初始化

```bash
# Docker 模式自动执行 sql/init.sql
# 本地模式需手动执行：
mysql -u root -p < sql/init.sql
```

## 架构分层

```
浏览器 (JSP)
    │
    ▼
Servlet（控制层）── 接收请求、调用 Service、转发/重定向
    │
    ▼
Service（业务层）── 参数校验、业务规则、密码加密
    │
    ▼
DAO（数据访问层）── JDBC PreparedStatement 操作 MySQL
    │
    ▼
MySQL (example_db.user)
```

## 路由映射

| 路径 | 方法 | Servlet | 功能 |
|:---|:---|:---|:---|
| `/login` | POST | LoginServlet | 用户登录 |
| `/register` | POST | RegisterServlet | 用户注册 |
| `/logout` | GET | LogoutServlet | 注销登录 |
| `/profile` | GET/POST | ProfileServlet | 查看/修改个人资料 |
| `/users` | GET | UserListServlet | 用户列表（需登录） |
| `/deleteUser` | POST | DeleteUserServlet | 删除用户（需登录） |

## 开发规范要点

- **编码**: 全局 UTF-8，通过 CharacterEncodingFilter 统一处理
- **会话管理**: Session 超时 30 分钟，使用 Cookie 追踪模式，登录时销毁旧 Session 防止固定会话攻击
- **密码安全**: MD5 + UUID 随机盐值，密码最短 6 位
- **SQL 注入防护**: 全部使用 PreparedStatement 参数化查询
- **数据库配置**: 本地通过 `jdbc.properties`，Docker 环境通过环境变量 (`DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`) 覆盖
- **Java 版本**: 源码与目标均为 Java 8，勿使用高版本语法
- **打包输出**: `target/user-management.war`，Dockerfile 直接 COPY 到 Tomcat webapps
