# Docker 生产部署设计

## 目标

为 Guangxi Travel 提供面向单台 Ubuntu 云服务器的生产部署方案。部署后通过一个域名访问 Vue 前端，`/api` 请求由 Nginx 转发到 Spring Boot，MySQL 和 Redis 数据在容器重建后仍然保留。

## 部署边界

本次包含：

- 前端、后端、MySQL、Redis 和 Nginx 的 Docker 镜像与 Compose 编排
- 前端 Vue Router history 模式回退
- `/api` 反向代理、上传大小和长请求超时配置
- MySQL、Redis 持久化卷
- 服务健康检查、依赖关系和自动重启
- 生产环境变量模板
- 本机数据库导出、服务器首次导入、更新和备份说明

本次不包含：

- 云服务器、域名或备案的实际购买与办理
- TLS 证书自动签发；首版先提供 HTTP 入口，并说明如何在宿主机或外部网关接入 HTTPS
- Kubernetes、集群高可用、对象存储迁移和自动化 CI/CD
- 自动提交或存储任何真实密码及第三方 API 密钥

## 总体架构

```text
Internet
   |
   v
Nginx :80
   |-- / and static assets --> Vue production build
   `-- /api/* -------------> Spring Boot :8080
                                  |-- MySQL :3306
                                  `-- Redis :6379
```

只有 Nginx 的 HTTP 端口暴露到宿主机。后端、MySQL 和 Redis 仅连接 Compose 内部网络，避免直接暴露管理端口。

## 容器设计

### frontend

使用多阶段镜像：

1. Node 阶段执行 `npm ci` 和 `npm run build`。
2. Nginx 阶段仅复制 `dist` 和站点配置。

Nginx 对不存在的前端路径回退到 `index.html`，保证 Vue Router 的 `createWebHistory()` 在刷新页面时正常工作。`/api/` 保留原始路径并转发给后端，因此现有前端相对 API 地址无需修改。

### backend

使用多阶段镜像：

1. Maven/JDK 17 阶段通过 Maven Wrapper 构建可执行 JAR。
2. JRE 17 阶段以非 root 用户运行 JAR。

容器通过环境变量读取数据库、Redis、JWT 和第三方 API 配置。Actuator 的 `/actuator/health` 用于健康检查。

### mysql

使用 MySQL 8，数据目录挂载命名卷。首次启动创建 `guangxi_travel` 数据库和专用应用用户。

仓库现有 Flyway 迁移只有论坛相关表，不能可靠地从空库建立完整系统。因此首次生产部署必须先从本机开发库导出完整 SQL，再导入生产数据库。Flyway 继续负责应用已有的增量迁移。

### redis

Redis 使用命名卷保存数据，并启用 AOF。Redis 只在内部网络可访问。Spring Boot 的 Redis host 和 port 改为可由环境变量覆盖，容器环境指向服务名 `redis`。

## 配置与密钥

仓库提交 `.env.example`，只包含变量名、安全示例和说明。真实 `.env`：

- 被 Git 忽略
- 包含 MySQL root 密码、应用密码、JWT 密钥和第三方 API 密钥
- 在服务器上由部署人员创建

生产环境不得依赖当前的默认 JWT 密钥。Compose 将对必需变量使用“未设置即报错”的语法，避免带着弱默认值启动。

主要变量：

- `MYSQL_ROOT_PASSWORD`
- `MYSQL_DATABASE`
- `MYSQL_USER`
- `MYSQL_PASSWORD`
- `JWT_SECRET`
- `AMAP_API_KEY`
- `QWEATHER_API_KEY`
- `DASHSCOPE_API_KEY`
- Aliyun OSS 和视觉服务相关变量

## 数据迁移

首次上线流程：

1. 停止对本机开发库的写入。
2. 使用 `mysqldump` 导出 `guangxi_travel` 的结构、数据、触发器和事件。
3. 将 SQL 备份通过安全通道上传到服务器，备份文件不进入 Git。
4. 启动 MySQL 和 Redis。
5. 将 SQL 导入 Compose 中的 MySQL。
6. 启动后端，等待健康检查通过。
7. 启动前端并执行冒烟检查。

备份策略使用 `mysqldump` 从 MySQL 容器导出到宿主机的私有备份目录。部署文档给出备份和恢复命令，但不在首版引入定时任务。

## 启动与更新

首次构建：

```bash
cp .env.example .env
# 编辑 .env
docker compose up -d mysql redis
# 导入数据库
docker compose up -d --build
```

常规更新：

```bash
git pull
docker compose up -d --build
```

数据库和 Redis 使用命名卷，因此重新构建应用容器不会删除数据。任何 `docker compose down -v` 操作都必须在文档中明确标记为破坏性操作。

## 故障处理

- MySQL 或 Redis 未健康时，后端不启动。
- 后端未健康时，Nginx 仍可启动，但 API 返回网关错误；通过 `docker compose ps` 和日志定位。
- 后端采用 `unless-stopped` 自动重启。
- 前端构建失败会阻止镜像生成，不替换当前运行版本。
- 数据库导入失败时保留 SQL 备份，清理目标库后重新导入；不修改源备份。

## 安全要求

- 服务器防火墙只开放 SSH、HTTP 和后续需要的 HTTPS。
- MySQL、Redis 和 8080 不映射到公网。
- 后端 CORS 在同源部署下限制为正式站点来源；若暂时无法动态配置，则依赖同源 Nginx 入口，并在上线清单中记录后续收紧项。
- `.env`、数据库备份、上传文件和私钥不提交 Git。
- 高德地图 JavaScript Key 的域名白名单必须加入正式域名。
- 上传接口由 Nginx 限制为 50 MB，并保留后端已有上限。

## 验证标准

静态验证：

- `docker compose config` 能成功解析
- 前端执行 `npm run build` 成功
- 后端执行 Maven 测试和打包成功
- 镜像均能构建

运行验证：

- `docker compose ps` 显示 MySQL、Redis 和后端健康
- 首页可访问，深层前端路由刷新不返回 404
- `/api` 请求可到达后端
- 登录、城市/景点读取、图片上传和 AI 长请求至少各完成一次冒烟测试
- 重启 Compose 后数据库中的测试数据仍然存在

## 交付文件

预计新增或修改：

- `compose.yaml`
- `.env.example`
- `.dockerignore`
- `frontend/Dockerfile`
- `frontend/nginx.conf`
- `backend/Dockerfile`
- `backend/src/main/resources/application.properties`
- `.gitignore`
- `docs/DEPLOYMENT.md`

