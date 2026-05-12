# AI Chat Application

## 🛠 技术栈
- Frontend: Vue 3 + Element Plus + Pinia + Vite
- Backend: Spring Boot 3 + Spring Data JPA + WebFlux (Reactive)
- Database: MySQL 8.0
- Cache: Redis 7
- Infrastructure: Docker Compose

## 🚀 启动指南 (How to Run)
0. **配置 API Key**: 在 `backend/src/main/resources/application.yml` 或 `application.properties` 中配置你的 OpenAI API 密钥 (如 `ai.api-key=sk-...`)。如果使用环境变量，请在运行前设置相应的环境变量。
1. 确保 Docker Desktop 已启动。
2. 在根目录执行：`docker compose up --build`
3. 等待容器启动完成...

## 🔗 服务地址 (Services)
- Frontend: http://localhost:3133
- Backend API: http://localhost:8133
- Database: localhost:3306 (user: root / pass: root)

## 🧪 测试账号
- Admin: admin / 123456 (预置数据)

## 📝 自测说明
### 交付完整性
- [x] 包含前后端源码、Docker配置、数据库脚本。
- [x] 支持 `docker compose up` 一键启动。
- [x] 全容器化（Frontend, Backend, MySQL, Redis）。

### 工程与架构
- 后端采用 Spring Boot 分层架构 (Controller, Service, Repository)。
- 实现了 WebFlux 流式接口 (`Flux<String>`) 模拟 AI 打字机效果。
- 前端使用 Vue 3 Composition API + Pinia 状态管理。
- 数据库与接口全链路支持 UTF-8，无乱码。

### 功能与交互
- 用户注册/登录 (JWT/Session based on implementation).
- 实时 AI 对话 (Streaming Response).
- 历史消息记录持久化存储 (MySQL).
- 响应式 UI 设计 (Element Plus).

## 🐳 Docker 镜像配置
后端构建使用了阿里云 Maven 镜像加速，前端构建配置了 npm 淘宝镜像。
