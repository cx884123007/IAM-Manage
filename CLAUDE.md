# CLAUDE.md

本文件为 Claude Code（claude.ai/code）在此仓库中工作时提供指导。

## 快速参考

```bash
# 后端（运行在 :8080）
cd iam-server && mvn spring-boot:run

# 前端（运行在 :5173，/api 代理到 :8080）
cd iam-web && npm run dev

# 生产构建
cd iam-web && npm run build

# 数据库初始化
mysql -u root -p < iam-server/src/main/resources/sql/init.sql
```

默认管理员：`admin` / `admin123`。数据库配置位于 `iam-server/src/main/resources/application.yml`（数据库 `iam_db`，用户 `iam_user`/`iam_pass_2024`）。

## 架构

IAM 账号管理系统：**Spring Boot 3.2 + Vue 3**，具备 RBAC 权限模型、JWT 双令牌认证、AOP 审计日志、动态菜单/按钮权限。

### 后端（`iam-server/`）

`com.iam` 包下采用标准分层架构：

```
controller → service（接口） → service.impl → mapper → entity
                                                   ↘ dto（请求） / vo（响应）
```

- **安全层**（`security/`）：`JwtTokenProvider` 签发/校验 HMAC-SHA 签名的 JWT，载荷包含 userId/username。`JwtAuthenticationFilter`（OncePerRequestFilter）提取 Bearer 令牌，校验后设置 `SecurityContextHolder` 认证信息，principal 为 userId。权限以 `null` authorities 存储 —— 鉴权通过方法级 `@PreAuthorize` 和前端权限编码实现，而非 Spring Security GrantedAuthority。
- **配置**（`config/`）：`SecurityConfig` 禁用 CSRF、设为无状态会话、放行 `/auth/login` 和 `/auth/register`，并将 JWT 过滤器插入到 `UsernamePasswordAuthenticationFilter` 之前。`MetaObjectHandlerConfig` 在 MyBatis-Plus 插入/更新时自动填充 `createTime`/`updateTime`。
- **AOP 日志**（`common/aspect/`）：在控制器方法上标注 `@OperationLog(module, action)` 触发 `OperationLogAspect`，记录操作人、IP、参数、耗时和结果到 `sys_operation_log` —— 即使发生异常也会记录（finally 块中 status=0）。
- **异常处理**（`common/exception/`）：`GlobalExceptionHandler`（@RestControllerAdvice）捕获 `BusinessException`、校验异常、认证异常和通用异常，统一返回 `Result<T>` 信封。
- **MyBatis-Plus**：逻辑删除通过 `deleted` 字段实现（1=已删除）。Mapper XML 路径 `classpath*:/mapper/**/*.xml`。使用 `LambdaQueryWrapper` 实现类型安全的查询。

### 前端（`iam-web/`）

Vue 3 Composition API（`<script setup>`）+ Element Plus：

- **请求流程**（`utils/request.js`）：Axios 实例，baseURL 为 `/api/v1`。请求拦截器附加 Bearer 令牌。响应拦截器：code≠200 提示错误；401 触发静默刷新令牌流程（POST `/auth/refresh` 携带 refresh token），失败后跳转 `/login`。
- **认证**（`utils/auth.js`）：access token 和 refresh token 分别存储在 `localStorage` 中，键名为 `access_token` 和 `refresh_token`。
- **路由**（`router/index.js`）：路由懒加载，通过 `meta.requiresAuth` 和 `meta.permission`（权限编码字符串）控制。导航守卫检查 token 是否存在。
- **权限指令**（`directives/permission.js`）：`v-permission="'code'"` 在用户无权限时从 DOM 中移除元素。支持数组实现"或"逻辑。
- **动态菜单**：Layout 侧边栏根据 `userStore.menus` 渲染（菜单树通过 `GET /auth/info` 获取）。`init.sql` 中的种子数据定义了菜单树结构 —— 菜单和按钮均为 `sys_permission` 中的行，通过 `type` 列区分（menu/button）。
- **状态管理**：`user`（认证状态、用户信息、权限数组、菜单树）和 `app`（侧边栏折叠状态）。

### RBAC 数据模型

```
sys_user ──< sys_user_role >── sys_role ──< sys_role_permission >── sys_permission
     │
     └── sys_dept（dept_id 外键）
```

权限是自引用的树形结构（`parent_id`）。`type` 区分菜单（在侧边栏渲染，有 `path`/`component`）和按钮（仅有 `permission_code`，如 `system:user:add`）。角色拥有权限，用户拥有角色。

### API 规范

所有接口以 `/api/v1` 为前缀。每个资源的 CRUD 模式如下：

| 资源 | 接口 | 备注 |
|------|------|------|
| Auth | `/auth/*` | 登录、注册、用户信息、刷新令牌、登出 |
| Users | `/users`、`/users/{id}` | + `/users/{id}/reset-password`、`/users/profile`、`/users/profile/password` |
| Roles | `/roles`、`/roles/all`、`/roles/{id}` | `/all` 返回扁平列表供下拉选择 |
| Permissions | `/permissions`、`/permissions/tree`、`/permissions/{id}` | `/tree` 返回树形结构 |
| Depts | `/depts`、`/depts/tree`、`/depts/{id}` | `/tree` 返回树形结构 |
| Logs | `/logs/operation`、`/logs/login` | 只读，通过 LogQueryDTO 查询 |

所有响应使用 `Result<T>` 封装：`{ code: 200, message: "操作成功", data: ... }`。错误码：400、401、403、404、500。

### 关键约定

- **Lombok** 在整个后端中使用 —— `@Data`、`@Slf4j`、`@RequiredArgsConstructor`（构造器注入，不使用 `@Autowired`）
- **逻辑删除**：MyBatis-Plus 的 `deleted` 列（0=正常，1=已删除）。框架自动追加 `WHERE deleted=0`。
- **表前缀**：所有表以 `sys_` 为前缀。实体类名省略前缀（如 `User` 映射到 `sys_user`）。
- **DTO/Entity 转换**：Service 层在 `toVO()` 私有方法中手动映射 DTO → Entity、Entity → VO。未使用 MapStruct/AutoMapper。
- **密码编码**：Spring Security 的 `BCryptPasswordEncoder`。使用 `passwordEncoder.matches(raw, encoded)` 校验。
- **登录日志**：在 `AuthServiceImpl.login()` 中记录 —— 捕获 IP、User-Agent 解析浏览器/操作系统。
