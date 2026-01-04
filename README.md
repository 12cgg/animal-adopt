# 宠物领养平台 (Animal Adopt Platform) 🐾

这是一个连接收容所/卖家与潜在领养者的综合宠物领养平台。该全栈应用程序涵盖了从浏览宠物到完成领养的整个流程，并具备实时通讯和基于角色的权限管理功能。

## 🛠 技术栈

### 后端 (Backend)
- **框架:** Spring Boot 3
- **数据库:** MySQL 8.0
- **ORM:** MyBatis
- **缓存与会话管理:** Redis
- **构建工具:** Maven
- **认证:** 基于 Token 的认证 (使用 Redis 存储)

### 前端 (Frontend)
- **框架:** Vue 3
- **构建工具:** Vite
- **路由:** Vue Router
- **HTTP 客户端:** Axios
- **UI 组件库:** Element Plus

## 🚀 功能特性

- **双角色系统:** 
  - **领养者 (Adopters):** 浏览宠物，提交领养申请，与卖家在线聊天。
  - **卖家 (Sellers):** 发布和管理宠物信息，审核领养申请，管理个人资料。
- **宠物管理:** 创建、更新和删除宠物信息，支持上传宠物图片。
- **领养流程:** 
  - 提交包含居住环境照片的领养申请。
  - 申请状态追踪 (待审核 Pending, 已批准 Approved, 已拒绝 Rejected)。
- **实时通讯:** 集成聊天系统，支持买家和卖家直接沟通。
- **搜索与筛选:** 根据宠物类型、状态和其他属性筛选宠物。
- **安全:** 安全的登录/注册机制，使用 Redis 管理 Token 有效期。

## ⚙️ 环境要求

- **Java:** JDK 17 或更高版本
- **Node.js:** v16 或更高版本
- **MySQL:** v8.0+
- **Redis:** v7.0+ (推荐使用 Docker)

## 📦 安装与启动指南

### 1. 基础设施准备

**Redis:**
启动 Redis 实例 (登录/认证功能必须):
```bash
docker run -d --name redis-local -p 6379:6379 redis:7-alpine
```

**数据库:**
1. 创建一个名为 `animaladopt` 的 MySQL 数据库。
2. 应用程序配置为自动更新 Schema (`create-drop` 或 `update`)，但你也可以手动导入：
   - `src/main/resources/data.sql` (表结构)
   - `src/main/resources/INdata.sql` (初始种子数据)

### 2. 后端配置
1. 打开 `src/main/resources/application.yml` 文件。
2. 确认你的 MySQL 连接信息：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/animaladopt...
       username: root
       password: your_password
   ```

### 3. 启动后端
在项目根目录下运行：
```bash
# Windows
mvnw spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```
*服务器将在端口 `8081` 上启动。*

### 4. 启动前端
打开一个新的终端窗口，进入前端目录：
```bash
cd adoptvue3
npm install
npm run dev
```
*前端将在端口 `5173` 上启动。*

## 📂 项目结构

```
animal-adopt/
├── src/
│   ├── main/java/org/example/animaladopt  # Spring Boot 控制器, 服务, Mapper
│   └── main/resources/
│       ├── mapper/                        # MyBatis XML Mappers
│       └── application.yml                # 后端配置文件
├── adoptvue3/                             # Vue 3 前端项目
│   ├── src/
│   │   ├── api/                           # API 接口封装
│   │   ├── views/                         # Vue 页面 (首页, 登录, 卖家中心等)
│   │   └── components/                    # 可复用组件
├── uploads/                               # 上传图片的存储目录
└── pom.xml                                # Maven 依赖配置
```

## 📝 API 接口概览

- `POST /auth/login` - 用户登录
- `POST /auth/register` - 用户注册
- `GET /api/pets` - 获取宠物列表
- `POST /api/adoption/request` - 提交领养申请
- `GET /api/seller/center` - 获取卖家中心数据
