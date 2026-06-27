# user-management-system 项目完善规格文档

> 版本: 1.2 | 日期: 2026-06-27 | 技术栈: Java 8 / Servlet 4.0 / JSP / MySQL 8.0 / Maven / Docker Compose / Tomcat 9

---

## 一、Purpose（目标）

将 user-management-system 从"基本可运行"提升至"课程设计可交付"状态。具体目标：

1. 补全 README.md，使任何开发者能在 3 分钟内理解项目并启动运行。
2. 补全单元测试骨架与核心 Service 层测试，验证注册/登录/更新/删除等业务逻辑正确性，测试覆盖率达到 Service 层方法 100%。
3. 修复 style.css 截断与缺失样式，确保所有 JSP 页面渲染完整、视觉一致。
4. 消除 XSS 漏洞，对所有 JSP 中的用户输入输出进行 HTML 转义。
5. 修复 DeleteUserServlet 和 ProfileServlet 的越权漏洞，确保用户只能操作自身数据。

---

## 二、Boundaries（范围界定）

### 纳入范围

| 编号 | 缺失项 | 优先级 | 说明 |
|:-----|:-------|:-------|:-----|
| S1 | README.md | 必须 | 项目说明、启动方式、功能截图占位 |
| S2 | 测试代码 | 必须 | pom.xml 加 JUnit 4 + Mockito；Service 层单元测试 |
| S3 | style.css 修复 | 必须 | 补全截断行 + 缺失样式类（16 个选择器） |
| S4 | XSS 防护 | 必须 | 创建 HtmlEscapeUtil 工具类；JSP 中所有 `<%= %>` 替换为转义输出 |
| S5 | 越权修复 | 必须 | DeleteUserServlet / ProfileServlet POST 从 session 取 userId |
| S6 | .env.example | 建议 | 环境变量模板文件，替代硬编码密码 |
| S7 | Javadoc 注释 | 建议 | 所有 public 类和 public 方法添加文档注释 |

### 排除范围（不做）

- 不引入 HikariCP 连接池（改动 DBUtil 核心逻辑，超出课程设计范围）
- 不替换 MD5 为 bcrypt（需引入第三方依赖且改动数据库字段长度，在课程报告中说明即可）
- 不配置 CI/CD 流水线和代码质量工具（非课程设计核心要求）
- 不重写前端框架或引入 JavaScript 构建工具
- 不添加角色权限表（RBAC），仅做简单的"只能操作自己"校验

---

## 三、Technical Approach（技术方案）

### S1 - README.md

在项目根目录创建 `README.md`，内容结构：

```
# 用户管理系统
## 项目简介（一段话）
## 技术栈表格
## 快速启动
  - Docker 一键部署（docker-compose up）
  - 本地开发（Maven + Tomcat）
## 功能说明（每个路由的功能描述）
## 项目结构（目录树）
## 数据库说明（init.sql）
## 注意事项（密码为演示用途、MD5 说明）
```

### S2 - 测试代码

**依赖引入（pom.xml）**：

```xml
<!-- JUnit 4 -->
<dependency>
    <groupId>junit</groupId>
    <artifactId>junit</artifactId>
    <version>4.13.2</version>
    <scope>test</scope>
</dependency>
<!-- Mockito（模拟 DAO 层） -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>3.12.4</version>
    <scope>test</scope>
</dependency>
```

**测试目录结构**：

```
src/test/java/com/example/usermanagement/
├── service/impl/
│   └── UserServiceImplTest.java    # Service 层单元测试
└── util/
    └── PasswordUtilTest.java        # 密码工具测试
```

**前置重构 — UserServiceImpl 可测试性改造**：

当前 `UserServiceImpl` 第 12 行硬编码了 `private UserDAO userDAO = new UserDAOImpl();`，Mockito 无法注入 mock DAO。必须在编写测试前完成重构：

```java
public class UserServiceImpl implements UserService {
    private UserDAO userDAO;

    // 无参构造：保持现有 Servlet 调用代码不变
    public UserServiceImpl() {
        this.userDAO = new UserDAOImpl();
    }

    // 带参构造：供测试注入 mock DAO
    public UserServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }
}
```

此改动不影响任何 Servlet 代码（它们通过 `new UserServiceImpl()` 创建实例），测试中通过 `new UserServiceImpl(mockDAO)` 注入模拟对象。

**测试策略**：
- UserServiceImpl 通过带参构造函数注入 Mockito mock 的 UserDAO，不依赖数据库连接
- 测试用例覆盖：注册成功、用户名重复、邮箱格式错误、密码过短、登录成功、登录密码错误、登录用户不存在、更新成功、更新邮箱冲突、删除成功、删除不存在用户
- PasswordUtil 测试：generateSalt 唯一性、encryptPassword 确定性、verifyPassword 正确/错误密码

**pom.xml 插件配置**：
- 在 `<plugins>` 中显式指定 `maven-surefire-plugin` 版本 **2.22.2**（与 Java 8 兼容的最新稳定版），确保 `mvn test` 可正常运行测试

### S3 - style.css 修复

**问题定位**：
- 第 288-290 行 `.info-value` 规则在 `font-weight: 500;` 处截断，缺少 `color` 属性和闭合花括号
- 缺失的选择器：`.message`、`.success`、`.error`、`.delete-warning`、`.warning-icon`、`.warning-text`、`.btn-danger`、`.user-list-container`、`.user-list-header`、`.user-count`、`.table-wrapper`、`.user-table`、`.empty-state`、`.empty-icon`、`footer`、`.container`（独立）— 共 16 个

**修复方案**：
1. 完成 `.info-value` 规则（添加 `color: #f0eeeb;` 和闭合 `}`）
2. 补全所有缺失的样式选择器，保持与现有暗色主题一致（背景 #1a1a1e、边框 #2e2e35、文字 #f0eeeb、强调色 #d4a373）
3. 所有新增样式遵循现有命名风格（kebab-case）和配色方案

### S4 - XSS 防护

**主方案：输出转义（JSP 层）+ 防御性输入校验**

**主要攻击路径说明**：

本项目存在以下 XSS 攻击入口，均为存储型（Stored XSS）——恶意输入入库后在多个用户页面持久化执行：

| 攻击路径 | 入口 | 触发页面 | 攻击向量示例 |
|:---------|:-----|:---------|:-------------|
| 用户名注入 | `register.jsp` 的 username 字段 | `index.jsp`（session 回显）、`users.jsp`（列表渲染） | `<script>alert(document.cookie)</script>` |
| 昵称注入 | `register.jsp` / `profile.jsp` 的 nickname 字段 | `profile.jsp`（资料展示）、`users.jsp`（列表渲染） | `<img src=x onerror=alert(1)>` |
| 邮箱注入 | `register.jsp` / `profile.jsp` 的 email 字段 | `profile.jsp`、`users.jsp` | `"><script>alert(1)</script>` |
| 错误消息回显 | `register.jsp` / `login.jsp` 的 error 参数 | 提交失败后回显同页面 | 极低风险，但统一转义 |

攻击后果：窃取用户 Session Cookie、伪造操作请求（CSRF 配合）、页面篡改钓鱼。

**输出转义（主要防线）**：自实现工具类 + JSP 替换

创建 `src/main/java/com/example/usermanagement/util/HtmlEscapeUtil.java`：

```java
public class HtmlEscapeUtil {
    /**
     * 将特殊字符转义为 HTML 实体，防止 XSS 攻击。
     * 转义: & < > " '
     */
    public static String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
```

**防御性输入校验（纵深防御）**：

在 `RegisterServlet` 和 `ProfileServlet` 的参数处理中，对 `username` 和 `nickname` 进行基础输入校验——拒绝包含 HTML 标签字符（`<`、`>`）的输入，返回明确的错误提示。此为纵深防御措施，即使输出转义被意外遗漏，恶意输入也无法以标签形式存入数据库。

**校验规则**：
- 适用字段：`username`（注册）、`nickname`（注册 + 资料修改）
- 拒绝条件：输入值包含 `<` 或 `>` 字符
- 错误提示：`"用户名/昵称不能包含 < 或 > 字符"`
- 不适用字段：`email`、`password`（email 有格式校验，password 不直接渲染到页面）

**实现示例**（在 Servlet 层参数获取之后、调用 Service 之前执行）：

```java
// RegisterServlet.doPost 中添加
if (username != null && (username.contains("<") || username.contains(">"))) {
    request.setAttribute("error", "用户名不能包含 < 或 > 字符");
    request.getRequestDispatcher("register.jsp").forward(request, response);
    return;
}
if (nickname != null && (nickname.contains("<") || nickname.contains(">"))) {
    request.setAttribute("error", "昵称不能包含 < 或 > 字符");
    request.getRequestDispatcher("register.jsp").forward(request, response);
    return;
}

// ProfileServlet.doPost 中添加（update 分支）
if (nickname != null && (nickname.contains("<") || nickname.contains(">"))) {
    request.setAttribute("error", "昵称不能包含 < 或 > 字符");
    doGet(request, response);
    return;
}
```

**注意**：输入校验在 Servlet 层执行（而非 Service 层），因为这是与 HTTP 请求绑定的展示层安全策略，与业务规则分离。Service 层的参数校验（用户名长度、邮箱格式等）保持不变。

**JSP 修改**（共 5 个文件）：
- 将所有 `<%= someVar %>` 替换为 `<%= HtmlEscapeUtil.escapeHtml(String.valueOf(someVar)) %>`
- 涉及字段：`username`、`email`、`nickname`、`success`、`error`
- 在 JSP 头部添加 `<%@ page import="com.example.usermanagement.util.HtmlEscapeUtil" %>`
- 注意：`createTime`、`userId`（Long）、`user.getId()` 等非用户输入的内部字段无需转义，但为统一性也做转义处理

### S5 - 越权修复

**DeleteUserServlet（第 25 行）**：
```java
// 修复前：从请求参数取 userId，任意登录用户可删除他人
Long userId = Long.parseLong(request.getParameter("userId"));

// 修复后：从 session 取当前登录用户 ID
Long userId = (Long) session.getAttribute("userId");
```

**ProfileServlet.doPost（第 57 行）**：
```java
// 修复前：从请求参数取 userId
Long userId = Long.parseLong(request.getParameter("userId"));

// 修复后：从 session 取当前登录用户 ID
Long userId = (Long) session.getAttribute("userId");
```

**对应 JSP 修改**：
- `profile.jsp` 第 64 行：删除 `<input type="hidden" name="userId" ...>` （不再需要，Servlet 从 session 获取）
- `profile.jsp` 第 86 行：同上，删除删除账号表单中的隐藏 userId 字段

### S6 - .env.example

创建项目根目录 `.env.example`（**说明文档**，非运行时配置文件）：

> **注意**：`DBUtil.java` 不会自动加载 `.env` 文件。它仅读取 `jdbc.properties`（本地开发）和系统环境变量（Docker 部署）。`.env.example` 的作用是为开发者提供环境变量参考模板，记录所有可配置项及其默认值。

```env
# 数据库配置（参考模板，DBUtil 通过 jdbc.properties 或系统环境变量读取）
# 本地开发：修改 src/main/resources/jdbc.properties
# Docker 部署：通过 docker-compose.yml 的 environment 配置或系统环境变量传入
DB_HOST=localhost
DB_PORT=3306
DB_NAME=example_db
DB_USER=root
DB_PASSWORD=your_password_here
```

同时更新 `.gitignore`，添加 `.env` 排除规则（确认 `.env` 不被提交）。

### S7 - Javadoc 注释

为以下所有 public 类和 public 方法添加 Javadoc：

| 文件 | 需注释的元素 |
|:-----|:------------|
| User.java | 类 + 所有 getter/setter |
| UserDAO.java | 接口 + 所有方法 |
| UserDAOImpl.java | 类 + 所有方法 |
| UserService.java | 接口 + 所有方法 |
| UserServiceImpl.java | 类 + 无参构造 + 带参构造(UserDAO) + 所有方法 |
| HtmlEscapeUtil.java | 类 + escapeHtml 方法 |
| PasswordUtil.java | 类 + 所有 public 方法 |
| DBUtil.java | 类 + getConnection 方法 |
| CharacterEncodingFilter.java | 类 + doFilter 方法 |
| 所有 Servlet 类 | 类 + doGet/doPost 方法 |

注释风格：中文，遵循 Javadoc 标准格式（`@param`、`@return`、`@throws`）。

---

## 四、Concrete Actions（执行步骤）

按依赖关系排序，同一编号内的子步骤需按序执行。

### 阶段一：基础设施（无代码依赖）

**1. 创建 README.md**
- 1.1 在项目根目录创建 `README.md`
- 1.2 包含：项目简介、技术栈表格、Docker 快速启动、本地开发启动、功能说明（6 个路由）、项目结构目录树、数据库说明、注意事项

**2. 创建 .env.example**
- 2.1 创建 `.env.example` 文件
- 2.2 确认 `.gitignore` 中包含 `.env` 规则

### 阶段二：安全修复（核心业务正确性）

**3. 修复越权漏洞**
- 3.1 修改 `DeleteUserServlet.java` 第 25 行：`request.getParameter("userId")` 改为 `session.getAttribute("userId")`
- 3.2 修改 `ProfileServlet.java` 第 57 行：同上
- 3.3 删除 `profile.jsp` 第 64 行和第 86 行的隐藏 userId 表单字段（越权修复后成为死代码，为避免测试者困惑必须清除）

**4. 实现 XSS 防护**
- 4.1 创建 `HtmlEscapeUtil.java`，实现 `escapeHtml` 方法
- 4.2 在 `RegisterServlet.doPost` 和 `ProfileServlet.doPost` 中添加防御性输入校验（纵深防御）：在调用 Service 之前，检查 `username`（仅注册）和 `nickname`（注册 + 资料修改）是否包含 `<` 或 `>` 字符，若包含则设置错误消息并直接 return/forward，拒绝入库。具体位置：RegisterServlet 在第 18-21 行参数获取之后、第 23 行 try 块之前插入校验；ProfileServlet 在 update 分支（第 57-59 行）参数获取之后、第 61 行 try 块之前插入校验
- 4.3 修改 `index.jsp`：转义 `session.getAttribute("username")` 输出
- 4.4 修改 `profile.jsp`：转义 `email`、`nickname`、`username`、`success`、`error` 输出
- 4.5 修改 `users.jsp`：转义 `username`、`email`、`nickname` 输出
- 4.6 修改 `login.jsp` 和 `register.jsp`：检查是否有未转义的回显字段（如错误消息），如有则处理

### 阶段三：前端修复

**5. 修复 style.css**
- 5.1 修复 `.info-value` 规则：补全 `color: #f0eeeb;` 和闭合 `}`
- 5.2 添加 `.message`（通用消息容器）、`.message.success`（绿色边框/背景）、`.message.error`（红色边框/背景）
- 5.3 添加 `.btn-danger`（红色删除按钮样式）
- 5.4 添加 `.user-list-container`、`.user-list-header`、`.user-count`、`.table-wrapper`、`.user-table`（含 thead/tbody/th/td）、`.empty-state`、`.empty-icon`
- 5.5 添加 `footer`、`.container`（通用容器，max-width + auto margin）、`.delete-warning`、`.warning-icon`、`.warning-text`
- 5.6 所有新增样式遵循暗色主题配色规范

### 阶段四：测试与文档

**6. 重构 UserServiceImpl 并补全测试代码**
- 6.1 **重构 `UserServiceImpl.java`**：将硬编码的 `private UserDAO userDAO = new UserDAOImpl();` 改为构造函数注入模式——添加无参构造（保持 Servlet 兼容）和 `UserServiceImpl(UserDAO dao)` 带参构造（供测试注入 mock）
- 6.2 修改 `pom.xml`：添加 JUnit 4.13.2（scope=test）和 Mockito 3.12.4（scope=test）依赖
- 6.3 修改 `pom.xml`：显式指定 maven-surefire-plugin 版本 2.22.2（Java 8 兼容）
- 6.4 创建目录 `src/test/java/com/example/usermanagement/service/impl/`
- 6.5 创建目录 `src/test/java/com/example/usermanagement/util/`
- 6.6 编写 `PasswordUtilTest.java`：测试盐值生成唯一性、密码加密确定性、密码验证正确/错误
- 6.7 编写 `UserServiceImplTest.java`：通过 `new UserServiceImpl(mockDAO)` 注入 Mockito mock，覆盖注册/登录/更新/删除的所有正常和异常分支
- 6.8 运行 `mvn test` 验证全部通过

**7. 补全 Javadoc 注释**
- 7.1 为 `User.java` 所有 public 元素添加 Javadoc
- 7.2 为 `UserDAO.java`、`UserDAOImpl.java` 添加 Javadoc
- 7.3 为 `UserService.java`、`UserServiceImpl.java` 添加 Javadoc
- 7.4 为 `PasswordUtil.java`、`DBUtil.java`、`HtmlEscapeUtil.java` 添加 Javadoc
- 7.5 为 `CharacterEncodingFilter.java` 添加 Javadoc
- 7.6 为所有 6 个 Servlet 类添加 Javadoc

### 阶段五：验证

**8. 整体验证**
- 8.1 运行 `mvn clean package`，确认构建成功无错误
- 8.2 运行 `mvn test`，确认所有测试通过
- 8.3 Docker 部署验证：`docker-compose up -d`，确认服务正常启动
- 8.4 XSS 防护双重验证：(1) 输入校验验证——在注册页面 nickname 字段输入 `<script>alert(1)</script>` 并提交，确认请求被拦截、页面显示"昵称不能包含 < 或 > 字符"错误提示且数据未入库；(2) 输出转义验证——通过 curl 或浏览器开发者工具直接提交含 `<script>` 标签的用户名到注册接口（绕过前端校验），注册成功后访问 users.jsp，确认页面源码中显示 `&lt;script&gt;` 转义文本而非执行脚本。验证后清理测试数据。
- 8.5 手动验证越权修复：使用浏览器开发者工具修改表单 userId，确认无法操作其他用户（修复后表单已无 userId 字段）

---

## 五、Success Criteria（成功标准）

| 编号 | 标准 | 验证方式 |
|:-----|:-----|:---------|
| C1 | README.md 存在且包含完整的项目说明、启动方式、功能描述 | 文件存在，内容不少于 100 行 |
| C2 | `mvn test` 全部通过，Service 层每个 public 方法至少有 2 个测试用例（正常 + 异常） | `mvn test` 输出 BUILD SUCCESS |
| C3 | style.css 无语法错误，所有 JSP 引用的 CSS 类均有定义 | 浏览器打开所有页面无样式缺失（无控制台 CSS 警告） |
| C4 | 所有 JSP 页面中用户可控数据均经过 HTML 转义输出（5 个 JSP 文件均已添加 HtmlEscapeUtil 调用），且 RegisterServlet 和 ProfileServlet 在 Servlet 层拒绝含 `<`/`>` 的 username/nickname 输入（纵深防御） | 双重验证：(1) 在 nickname 字段输入 `<script>alert(1)</script>` 提交，确认被输入校验拦截并返回明确错误提示；(2) 直接通过 curl 或开发者工具绕过前端提交含标签的 username，确认 users.jsp 页面显示转义后的原文字（`&lt;script&gt;`）而非执行脚本 |
| C5 | DeleteUserServlet 仅能删除当前登录用户，ProfileServlet 仅能修改当前登录用户，profile.jsp 无残留 hidden userId 字段 | 修复后表单已移除 hidden userId 字段；修改表单提交参数后，服务器返回 session 中的 userId 而非表单值 |
| C6 | `.env.example` 存在，`.gitignore` 排除 `.env` | 文件存在，`git status` 不显示 `.env` |
| C7 | 所有 public 类和方法有 Javadoc 注释 | IDE 或 `mvn javadoc:javadoc` 无缺失警告 |
| C8 | `mvn clean package` 构建成功，WAR 包可正常部署 | `target/user-management.war` 生成，Docker 容器正常启动 |

---

## 六、Contingency（回滚策略）

### Git 分支保护

- 所有修改在独立分支 `fix/project-polish` 上进行，不直接修改 `master`
- 每个阶段完成后提交一次，commit message 遵循格式：`fix: [S编号] 简述` 或 `feat: [S编号] 简述`

### 分阶段回滚

| 阶段 | 如果失败 | 回滚命令 |
|:-----|:---------|:---------|
| S3 越权修复 | 功能回归，页面报错 | `git revert <commit>` |
| S4 XSS 防护 | 转义逻辑导致正常内容显示异常（如双重转义） | 检查 HtmlEscapeUtil 逻辑，修正转义时机；若紧急则 revert |
| S5 style.css | 样式冲突导致页面布局错乱 | `git checkout master -- src/main/webapp/css/style.css` |
| S6 测试代码 | 测试与实际 Service 行为不匹配 | 修正测试用例，不影响生产代码（scope=test） |
| S7 Javadoc | 注释不影响运行时行为，无需回滚 | N/A |

### 紧急回滚

```bash
# 完整回滚到修改前状态
git checkout master

# 回滚单个文件
git checkout master -- <file-path>

# 回滚整个分支的合并
git revert -m 1 <merge-commit>
```

### 风险缓解

- **HtmlEscapeUtil 双重转义风险**：如果 Servlet 层已经设置了转义后的值到 request attribute，JSP 再次转义会导致 `&amp;lt;` 显示。缓解措施：确认所有 Servlet 传递的 attribute 值均为原始值，转义仅在 JSP 输出层执行。
- **Mockito 版本兼容性**：Mockito 3.x 需要 Java 8+，与项目兼容。若遇到 PowerMock 需求（如 mock static 方法），可降级为 Mockito 2.x 或引入 mockito-inline。
- **style.css 大改风险**：新增样式可能与已有样式冲突。缓解措施：逐个添加选择器，每添加一个后在浏览器中验证，而非一次性替换整个文件。

---

## 附录：修改文件清单

| 操作 | 文件路径 | 说明 |
|:-----|:---------|:-----|
| 新建 | `README.md` | 项目说明文档 |
| 新建 | `.env.example` | 环境变量模板 |
| 新建 | `src/main/java/.../util/HtmlEscapeUtil.java` | XSS 转义工具类 |
| 新建 | `src/test/java/.../service/impl/UserServiceImplTest.java` | Service 层测试 |
| 新建 | `src/test/java/.../util/PasswordUtilTest.java` | 密码工具测试 |
| 修改 | `pom.xml` | 添加 JUnit、Mockito、surefire-plugin |
| 修改 | `src/main/webapp/css/style.css` | 修复截断 + 补全缺失样式 |
| 修改 | `src/main/java/.../servlet/DeleteUserServlet.java` | 修复越权（session 取 userId） |
| 修改 | `src/main/java/.../servlet/ProfileServlet.java` | 修复越权（session 取 userId） |
| 修改 | `src/main/java/.../service/impl/UserServiceImpl.java` | 重构：添加构造函数注入支持 DAO mock 测试 |
| 修改 | `src/main/webapp/profile.jsp` | 删除 hidden userId + XSS 转义 |
| 修改 | `src/main/webapp/index.jsp` | XSS 转义 |
| 修改 | `src/main/webapp/users.jsp` | XSS 转义 |
| 修改 | `src/main/webapp/login.jsp` | 检查并修复 XSS（如有） |
| 修改 | `src/main/webapp/register.jsp` | 检查并修复 XSS（如有） |
| 修改 | `.gitignore` | 添加 .env 排除规则 |
| 修改 | 所有 Java 源文件 | 添加 Javadoc 注释 |
