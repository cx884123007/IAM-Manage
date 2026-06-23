# IAM 账号管理系统

基于 **Spring Boot 3 + Vue 3** 的全栈账号管理系统，提供用户管理、角色权限(RBAC)、部门管理、操作审计等完整功能。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.2, Java 17 |
| 安全认证 | Spring Security + JWT (jjwt 0.12) |
| ORM | MyBatis-Plus 3.5 |
| 数据库 | MySQL 8.0 |
| 前端框架 | Vue 3 (Composition API) |
| 构建工具 | Vite 5 |
| UI 组件库 | Element Plus 2.5 |
| 状态管理 | Pinia |
| 路由 | Vue Router 4 |
| HTTP 客户端 | Axios |

## 功能模块

- **用户认证**：登录/注册，JWT 双令牌机制(access + refresh)，密码 BCrypt 加密
- **用户管理**：用户增删改查，分页搜索，部门归属，角色分配，密码重置
- **角色管理**：角色 CRUD，权限树分配
- **菜单权限**：菜单/按钮级权限树管理，动态菜单渲染
- **部门管理**：部门树结构管理
- **操作日志**：AOP 自动记录操作日志，支持模块/用户/时间筛选
- **登录日志**：记录每次登录的 IP、浏览器、操作系统、结果

## 快速开始

### 前置条件

- JDK 17+
- Maven 3.6+
- Node.js 18+
- MySQL 8.0+

### 1. 初始化数据库

```bash
mysql -u root -p < iam-server/src/main/resources/sql/init.sql
```

### 2. 修改数据库配置

编辑 `iam-server/src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/iam_db?...
    username: root
    password: your_password
```

### 3. 启动后端

```bash
cd iam-server
mvn spring-boot:run
```

后端服务启动在 `http://localhost:8080`

### 4. 启动前端

```bash
cd iam-web
npm install
npm run dev
```

前端服务启动在 `http://localhost:5173`

### 5. 登录系统

默认管理员账号：
- 用户名：`admin`
- 密码：`admin123`

## 项目结构

```
IAM-Manage/
├── iam-server/                       # 后端 Spring Boot 项目
│   ├── pom.xml
│   └── src/main/java/com/iam/
│       ├── IamApplication.java       # 启动类
│       ├── config/                   # 配置类 (Security, CORS, MyBatis-Plus)
│       ├── controller/               # REST 控制器
│       ├── service/                  # 业务接口
│       │   └── impl/                 # 业务实现
│       ├── mapper/                   # MyBatis-Plus Mapper
│       ├── entity/                   # 数据实体
│       ├── dto/                      # 请求 DTO
│       ├── vo/                       # 响应 VO
│       ├── security/                 # JWT 认证 (TokenProvider, Filter)
│       └── common/                   # 通用类 (Result, 异常处理, AOP 日志)
│
├── iam-web/                          # 前端 Vue 3 项目
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── main.js                   # 入口
│       ├── App.vue
│       ├── router/index.js           # 路由配置 + 导航守卫
│       ├── store/                    # Pinia 状态管理
│       ├── api/                      # API 请求模块
│       ├── views/                    # 页面组件
│       │   ├── login/                # 登录页
│       │   ├── dashboard/            # 仪表盘
│       │   ├── user/                 # 用户管理
│       │   ├── role/                 # 角色管理
│       │   ├── permission/           # 菜单权限管理
│       │   ├── dept/                 # 部门管理
│       │   └── log/                  # 日志管理
│       ├── components/layout/        # 布局组件
│       ├── directives/               # 自定义指令 (v-permission)
│       └── utils/                    # 工具函数 (axios 封装, token 管理)
│
└── README.md
```

## API 概览

所有 API 均以 `/api/v1` 为前缀，除登录/注册外均需携带 JWT Token（Header: `Authorization: Bearer <token>`）。

| 模块 | 接口 | 方法 | 说明 |
|------|------|------|------|
| Auth | `/auth/login` | POST | 登录 |
| Auth | `/auth/register` | POST | 注册 |
| Auth | `/auth/info` | GET | 获取当前用户信息（含权限和菜单） |
| Auth | `/auth/refresh` | POST | 刷新 Token |
| Auth | `/auth/logout` | POST | 退出 |
| Users | `/users` | GET/POST | 用户列表 / 创建用户 |
| Users | `/users/{id}` | GET/PUT/DELETE | 用户详情/更新/删除 |
| Users | `/users/{id}/reset-password` | PUT | 重置密码 |
| Users | `/users/profile` | PUT | 修改个人信息 |
| Users | `/users/profile/password` | PUT | 修改密码 |
| Roles | `/roles` | GET/POST | 角色列表 / 创建 |
| Roles | `/roles/all` | GET | 全部角色(下拉用) |
| Roles | `/roles/{id}` | GET/PUT/DELETE | 角色详情/更新/删除 |
| Permissions | `/permissions/tree` | GET | 权限树 |
| Permissions | `/permissions` | POST | 创建权限 |
| Permissions | `/permissions/{id}` | GET/PUT/DELETE | 权限详情/更新/删除 |
| Depts | `/depts/tree` | GET | 部门树 |
| Depts | `/depts` | POST | 创建部门 |
| Depts | `/depts/{id}` | GET/PUT/DELETE | 部门详情/更新/删除 |
| Logs | `/logs/operation` | GET | 操作日志列表 |
| Logs | `/logs/login` | GET | 登录日志列表 |

## 权限控制

系统采用 RBAC 模型，权限分为菜单和按钮两种类型：

- **菜单权限**：控制左侧菜单的显示，通过 `sys_permission` 表配置
- **按钮权限**：控制页面按钮的显示，使用 `v-permission` 指令

前端按钮权限控制示例：
```vue
<el-button v-permission="'system:user:add'">新增用户</el-button>
<el-button v-permission="['system:user:edit', 'system:user:delete']">批量操作</el-button>
```

## 安全特性

- JWT 双令牌：access token (2h) + refresh token (7d)
- 密码 BCrypt 加密存储
- Spring Security 方法级权限控制 (`@PreAuthorize`)
- 全局异常处理，统一返回格式
- 前端路由守卫 + 请求拦截器自动刷新 Token
- CORS 跨域配置
