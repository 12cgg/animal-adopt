# 宠物领养平台（Animal Adopt Platform）

这是一个完整的宠物领养平台示例工程，包含后端（Spring Boot + MyBatis）和前端（Vue 3 + Vite + Element Plus）。适合作为学习、演示或二次开发的起点。

---

## 主要内容（高层概要）

- 后端：Spring Boot 3 + MyBatis，使用 Maven 管理依赖。
- 前端：Vue 3 + Vite，使用 Element Plus 作为 UI 库，Axios 负责与后端通信。
- 数据库：MySQL（示例使用 8.x）；同时支持本地 H2（测试）
- 缓存/会话：Redis（用于 Token 管理和会话）
- 静态文件/上传：项目中存在 `uploads/` 目录，用于存放头像、宠物图片等上传文件。

---

## 环境要求

- Java 17 或更高（推荐使用 AdoptOpenJDK / Temurin）
- Maven (项目包含 `mvnw` / `mvnw.cmd`，可使用自带的 wrapper)
- Node.js v16+（用于前端构建与本地开发）
- MySQL 8.0+
- Redis 7+

---

## 快速开始（本地开发）

下面包含后端和前端的启动步骤（Windows 环境示例）。如在 macOS/Linux 上执行，请将 `mvnw.cmd` 换成 `./mvnw`、将 `npm`/`node` 命令在对应环境中运行。

### 1) 准备 Redis（可选，但推荐）

推荐使用 Docker 启动一个本地 Redis：

```bash
# Windows (PowerShell / CMD) 示例
docker run -d --name redis-local -p 6379:6379 redis:7-alpine
```

> 若不使用 Redis，某些基于 Token 的会话管理功能可能不可用或需要更改实现。

### 2) 准备 MySQL

1. 创建数据库，例如：`animaladopt`。
2. 修改后端配置文件 `src/main/resources/application.yml` 中的 datasource 节点，设置你的 MySQL 连接信息（url、username、password）。

application.yml 中相关示例位置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/animaladopt?useSSL=false&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8
    username: root
    password: 123456
```

项目在 resources 中提供了两个 SQL 文件：
- `src/main/resources/data.sql`：表结构（可用于手动导入）
- `src/main/resources/INdata.sql`：示例初始数据

> 注意：当前 application.yml 配置为 `jpa.hibernate.ddl-auto: create-drop`，开发环境可能会自动创建表并在应用停止时删除，请根据需要修改为 `update` 或 `none`。

### 3) 启动后端（Spring Boot）

在项目根目录下运行（Windows）：

```bash
# 使用 Maven Wrapper（Windows）
mvnw.cmd spring-boot:run
```

Linux / macOS：

```bash
./mvnw spring-boot:run
```

默认后端服务监听端口：8081（可在 `application.yml` 中修改）。

成功启动后，你应能在浏览器或 Postman 中访问接口，例如：
http://localhost:8081/actuator/ 或项目中自定义的 API 路径。

### 4) 启动前端（Vue 3 + Vite）

前端位于 `adoptvue3` 目录：

```bash
cd adoptvue3
npm install
npm run dev
```

开发服务器默认端口：5173（Vite 默认）——启动后会在控制台显示确切地址。

前端与后端的接口地址由源码中的 Axios 调用决定（请检查 `adoptvue3/src/api` 下的文件），如果需要更改后端地址，可在各个 API 文件中修改 base URL 或在开发环境中使用 Vite 的代理（修改 `adoptvue3/vite.config.ts`）。

### 5) 构建生产包

后端构建（生成可运行的 jar）：

```bash
# 使用 Maven 构建
mvnw.cmd clean package
# 生成的 jar 在 target/ 目录下，例如：target/animal-adopt-0.0.1-SNAPSHOT.jar
java -jar target\animal-adopt-0.0.1-SNAPSHOT.jar
```

前端生产构建：

```bash
cd adoptvue3
npm run build
```

构建完成后，前端构建输出位于 `adoptvue3/dist`（或 Vite 配置指定的目录），你可以把静态资源部署到任意静态服务器，或与后端结合部署（例如将 `dist` 的内容复制到 Spring Boot 的静态资源目录）。

---

## 配置与注意事项

- 后端重要配置文件：`src/main/resources/application.yml`（数据库、Redis、端口等）
- 前端重要位置：`adoptvue3/src/api/*`（Axios API 封装）、`adoptvue3/vite.config.ts`（Vite 配置及代理）
- 上传文件（头像、宠物图片）目录：`uploads/`。开发时可直接使用该目录作为静态资源。
- 默认示例账号/数据：如果需要快速体验，可以导入 `INdata.sql` 中的样例数据（用户名/密码等请查看 SQL 内容）。

---

## 常见问题（FAQ）

Q: 启动后访问前端报错跨域（CORS）？
A: 后端需要开启 CORS 或在 Spring Boot 中配置允许来自开发服务器端口（例如 http://localhost:5173）的跨域请求；也可在前端使用 Vite 的代理将请求转发到后端。

Q: 为什么应用没有使用我修改的 SQL 文件？
A: 请检查 application.yml 中的 `spring.sql.init.mode` 和 Hibernate 的 `ddl-auto` 配置，可能会影响是否自动执行 `data.sql` 或是否覆盖数据库结构。

Q: 如何调试文件上传路径？
A: 检查后端接收 multipart 文件的配置（`spring.servlet.multipart.*`）以及上传代码中保存路径；本项目默认 `location: /tmp`，可以根据需要改为项目内 uploads 目录或其他位置。

---

## 项目结构（简要）

```
animal-adopt/
├─ src/main/java/...        # 后端 Java 源代码（controller/service/mapper/pojo）
├─ src/main/resources/      # 配置与 MyBatis mapper XML
│  ├─ mapper/
│  ├─ application.yml
│  ├─ data.sql
│  └─ INdata.sql
├─ adoptvue3/               # 前端 Vue 3 项目（Vite）
├─ uploads/                 # 存放头像、宠物图片等上传文件
├─ pom.xml
└─ README.md                # 本文件
```

---

## 简要 API 列表（示例）

- POST /auth/login — 用户登录
- POST /auth/register — 用户注册
- GET /api/pets — 获取宠物列表
- POST /api/adoption/request — 提交领养申请
- GET /api/sellers/{sellerId}/evaluations — 获取某卖家的评价（前端示例使用）

（详尽 API 请参阅项目内 controller 定义或 `docs/openapi.yaml`）
