# 企业内部OA办公系统

## 项目简介

企业内部OA办公系统是一套面向大型企业（200人以上）的综合办公自动化平台，旨在通过数字化手段提升企业运营效率和员工办公体验。

**核心价值**：为企业提供一站式的数字化办公解决方案，实现审批流程自动化、考勤管理规范化、文档管理集中化、沟通通知即时化。

## 技术栈

- **前端**：Vue 3 + TypeScript + Element Plus
- **后端**：Spring Boot + Spring Cloud + MyBatis-Plus
- **数据库**：PostgreSQL + Redis
- **存储**：MinIO
- **消息队列**：RabbitMQ
- **部署**：Docker + Kubernetes
- **移动端**：uni-app

## 项目结构

```
├── README.md                # 项目说明文档
├── LICENSE                  # 许可证文件
├── .gitignore              # Git忽略文件
├── docker-compose.yml      # Docker Compose配置
├── k8s/                    # Kubernetes配置
├── docs/                   # 项目文档
│   ├── api/                # API文档
│   ├── deployment/         # 部署文档
│   └── architecture/       # 架构文档
├── frontend/               # 前端代码
├── backend/                # 后端代码
├── mobile/                 # 移动端代码
└── scripts/                # 脚本文件
```

## 核心功能

- **审批流程**：多类型审批、灵活流程配置、高级审批功能
- **考勤管理**：多考勤方式、外部设备对接、考勤统计报表
- **文档管理**：按部门/项目分组存储、文档版本控制、精细化权限管理
- **公告通知**：多类型公告、多通知方式、已读未读状态跟踪
- **组织架构管理**：多级部门组织架构、岗位管理、员工人事流程
- **权限管理**：多层次权限控制、角色管理、权限变更审计
- **系统集成**：外部系统对接、开放API接口、数据双向同步

## 开发环境搭建

### 前端开发

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

### 后端开发

```bash
# 进入后端目录
cd backend

# 安装依赖
mvn install

# 启动开发服务器
mvn spring-boot:run
```

### 移动端开发

```bash
# 进入移动端目录
cd mobile

# 安装依赖
npm install

# 启动开发服务器
npm run dev:mp-weixin  # 微信小程序开发
npm run dev:h5         # H5开发
```

## 部署说明

### Docker Compose部署

```bash
# 启动服务
docker-compose up -d

# 停止服务
docker-compose down
```

### Kubernetes部署

```bash
# 部署到Kubernetes
kubectl apply -f k8s/

# 查看部署状态
kubectl get pods
```

## 开发规范

- 代码风格：遵循项目开发规范
- Git工作流：Git Flow
- 提交规范：Conventional Commits
- 代码审查：Pull Request机制

## 项目文档

- **产品概述**：`specs/产品概述.md`
- **技术栈选型**：`specs/技术栈.md`
- **项目结构**：`specs/项目结构.md`
- **开发规范**：`specs/开发规范.md`
- **开发路线图**：`specs/开发路线图.md`

## 联系方式

如有问题，请联系项目管理员。
