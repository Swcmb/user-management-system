# 用户管理系统（User Management System）

基于 Java Servlet + JSP + MySQL 的 B/S 架构用户管理系统，支持用户注册、登录、个人资料管理以及管理员对用户的列表查看与删除。

## 功能特性

- **用户注册** -- 用户名、密码（MD5+盐值加密）、邮箱、昵称注册
- **用户登录/注销** -- 基于 HttpSession 的会话管理
- **个人资料** -- 查看与修改个人信息（昵称、邮箱、密码）
- **用户列表** -- 查看所有已注册用户
- **删除用户** -- 管理员可删除指定用户
- **安全防护** -- PreparedStatement 防 SQL 注入、全局 UTF-8 编码过滤、Session 固定攻击防护

## 技术栈

| 层次 | 技术 | 版本 |
|:---|:---|:---|
| 后端语言 | Java | 1.8 (JDK 8) |
| Web 框架 | Servlet + JSP | Servlet API 4.0.1 |
| 数据库 | MySQL | 8.0 |
| JDBC 驱动 | mysql-connector-java | 8.0.28 |
| 构建工具 | Maven | 3.x |
| 应用服务器 | Tomcat（Maven 插件） | tomcat7-maven-plugin |
| 容器化 | Docker + Docker Compose | - |
| 密码加密 | MD5 + Salt | - |

## 快速开始

### 方式一：本地运行（需本地 MySQL）

**前置条件：** 已安装 JDK 8、Maven 3.x、MySQL 8.0。

```bash
# 1. 初始化数据库
mysql -u root -p < sql/init.sql

# 2. 修改数据库连接配置（如需）
#    编辑 src/main/resources/jdbc.properties

# 3. 构建并运行
mvn clean package
mvn tomcat7:run
```

访问 http://localhost:8080 即可使用。

### 方式二：Docker 一键部署

**前置条件：** 已安装 Docker 及 Docker Compose。

```bash
# 构建并启动容器（MySQL + Web）
docker-compose up -d

# 查看日志
docker-compose logs -f web

# 停止并清理
docker-compose down -v
```

访问 http://localhost:8080 即可使用。数据库初始化由容器自动完成。

## 项目结构

```
qz/
├── pom.xml                                    # Maven 构建配置（WAR 包）
├── Dockerfile                                 # Tomcat 9 + JDK 8 镜像
├── docker-compose.yml                         # MySQL 8.0 + Web 双容器
├── sql/
│   └── init.sql                               # 数据库初始化（user 表 DDL）
├── src/main/
│   ├── java/com/example/usermanagement/
│   │   ├── model/User.java                    # 用户实体（POJO）
│   │   ├── dao/UserDAO.java                   # DAO 接口
│   │   ├── dao/impl/UserDAOImpl.java          # JDBC 实现
│   │   ├── service/UserService.java           # Service 接口
│   │   ├── service/impl/UserServiceImpl.java  # 业务逻辑
│   │   ├── servlet/
│   │   │   ├── LoginServlet.java              # 登录处理
│   │   │   ├── RegisterServlet.java           # 注册处理
│   │   │   ├── LogoutServlet.java             # 注销处理
│   │   │   ├── ProfileServlet.java            # 个人资料
│   │   │   ├── UserListServlet.java           # 用户列表
│   │   │   └── DeleteUserServlet.java         # 删除用户
│   │   ├── filter/
│   │   │   └── CharacterEncodingFilter.java   # UTF-8 编码过滤器
│   │   └── util/
│   │       ├── DBUtil.java                    # JDBC 连接工具
│   │       └── PasswordUtil.java              # 密码加密工具
│   ├── resources/
│   │   └── jdbc.properties                    # 数据库连接配置
│   └── webapp/
│       ├── WEB-INF/web.xml                    # Servlet/Filter 映射
│       ├── css/style.css                      # 样式表
│       ├── login.jsp                          # 登录页
│       ├── register.jsp                       # 注册页
│       ├── index.jsp                          # 首页（需登录）
│       ├── profile.jsp                        # 个人资料页
│       └── users.jsp                          # 用户列表页
└── target/
    └── user-management.war                    # 可部署 WAR 包
```

## 架构分层

```
浏览器（JSP 页面）
    │
    v
Servlet（控制层）── 接收请求、调用 Service、转发/重定向
    │
    v
Service（业务层）── 参数校验、业务规则、密码加密
    │
    v
DAO（数据访问层）── JDBC PreparedStatement 操作 MySQL
    │
    v
MySQL（example_db.user 表）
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

## 数据库说明

- **数据库名：** `example_db`
- **表名：** `user`
- **主要字段：** `id`（主键）、`username`、`password`、`salt`、`email`、`nickname`、`create_time`、`update_time`
- **密码存储：** MD5 摘要 + UUID 随机盐值，不存储明文密码

## Docker 环境变量

Docker 部署时可通过以下环境变量覆盖数据库连接配置：

| 变量 | 默认值 | 说明 |
|:---|:---|:---|
| `DB_HOST` | `db` | 数据库主机 |
| `DB_PORT` | `3306` | 数据库端口 |
| `DB_NAME` | `example_db` | 数据库名 |
| `DB_USER` | `root` | 数据库用户名 |
| `DB_PASSWORD` | `root` | 数据库密码 |
