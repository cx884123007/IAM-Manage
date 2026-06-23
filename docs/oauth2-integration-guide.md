# IAM 单点登录接入文档

> 面向业务系统开发人员 — 五分钟完成 SSO 接入  
> 更新日期：2026-06-03

---

## 1. 快速理解

IAM 单点登录采用 **OAuth2.0 授权码模式**，核心流程三步：

```
① 浏览器跳转 IAM 登录页  →  ② 用户登录后带回 code  →  ③ 后端用 code 换 token
```

业务系统需要做的：

| 步骤 | 谁来做 | 做什么 |
|------|--------|--------|
| 构造授权地址 | 业务系统前端 | 拼接 URL 让浏览器跳转到 IAM 登录页 |
| 接收回调 code | 业务系统后端 | 提供一个回调接口，接收 `code` 参数 |
| code 换 token | 业务系统后端 | POST 请求 IAM，用 code 换取 `access_token` |
| 获取账号信息 | 业务系统后端 | GET 请求 IAM，用 token 获取当前登录账号 |

---

## 2. 接入准备

联系 IAM 管理员获取以下信息：

| 参数 | 示例值 | 用途 |
|------|--------|------|
| 授权地址 | `https://iam.example.com/oauth/authorize` | 浏览器跳转的登录页 |
| Token 地址 | `https://iam.example.com/oauth/token` | code 换 token 的服务端接口 |
| 用户信息地址 | `https://iam.example.com/api/v1/auth/userinfo` | 获取账号信息的接口 |
| `client_id` | `my_app_001` | IAM 分配给业务系统的客户端标识 |
| `client_secret` | `aB3xK9mW...` | 客户端密钥，**仅后端使用，严禁前端暴露** |
| 回调地址 | `https://biz.example.com/auth/callback` | 需提前向 IAM 管理员注册 |

> `client_secret` 请存入环境变量或密钥管理服务，禁止硬编码或提交到代码仓库。

---

## 3. 接入流程

### 3.1 构造授权地址

业务系统前端将用户浏览器重定向到 IAM 登录页：

```
https://iam.example.com/oauth/authorize
  ?client_id=my_app_001
  &redirect_uri=https://biz.example.com/auth/callback
  &scope=openid+profile+email
  &state=随机字符串
```

| 参数 | 必填 | 说明 |
|------|------|------|
| `client_id` | ✅ | IAM 管理员提供的客户端标识 |
| `redirect_uri` | ✅ | 登录成功后的回调地址，必须与注册的一致 |
| `scope` | 否 | 控制返回哪些账号字段，空格替换为 `+`，不传则仅返回 `accountNo` |
| `state` | 推荐 | 随机字符串，回调时原样返回，用于防 CSRF 和恢复业务上下文 |

**用户看到的效果**：浏览器打开一个独立的 IAM 登录页（渐变紫蓝背景 + 居中白色卡片），输入**账号**和**密码**。

### 3.2 处理回调

用户登录成功后，IAM 将浏览器 302 重定向到 `redirect_uri`，并在 URL 上附带参数：

```
https://biz.example.com/auth/callback?code=a1b2c3d4e5f6&state=原state值
```

| 参数 | 说明 |
|------|------|
| `code` | **一次性授权码**，有效期 5 分钟，用完即废 |
| `state` | 与上一步传入的值一致，**务必校验** |

业务系统后端需实现一个 `GET /auth/callback` 接口来接收这两个参数：

1. 校验 `state` 与发起授权时一致（不一致则拒绝）
2. 拿到 `code`，执行下一步 token 交换

### 3.3 code 换 token

**服务端对服务端** 调用（用户浏览器不参与）：

```
POST https://iam.example.com/oauth/token
Content-Type: application/json

{
  "code": "a1b2c3d4e5f6",
  "client_id": "my_app_001",
  "client_secret": "aB3xK9mW...",
  "grant_type": "authorization_code"
}
```

IAM 验证通过后返回：

```json
{
  "code": 200,
  "data": {
    "accessToken": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": "eyJhbGciOiJIUzUxMiJ9...",
    "tokenType": "bearer",
    "expiresIn": 7200000,
    "scope": "openid profile email"
  }
}
```

| 字段 | 说明 |
|------|------|
| `accessToken` | 访问令牌（JWT），**有效期 2 小时** |
| `refreshToken` | 刷新令牌，**有效期 7 天** |
| `expiresIn` | `accessToken` 过期时间（毫秒） |
| `scope` | 本次授权的数据范围 |

### 3.4 获取账号信息

用 `accessToken` 调用用户信息接口：

```
GET https://iam.example.com/api/v1/auth/userinfo
Authorization: Bearer {accessToken}
```

返回示例（scope=openid+profile+email）：

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "accountNo": "BIZ001",
    "name": "张三",
    "email": "zhangsan@example.com",
    "description": "技术部-前端组员工"
  }
}
```

### 3.5 刷新 Token

`accessToken` 过期前，用 `refreshToken` 换取新令牌：

```
POST https://iam.example.com/api/v1/auth/refresh
Authorization: Bearer {refreshToken}
```

返回格式同 token 交换，scope 自动继承。

---

## 4. Scope 说明

Scope 控制 `/auth/userinfo` 返回哪些字段，在构造授权地址时通过 `scope` 参数传入（多个用空格或 `+` 分隔）。

| Scope | 返回字段 | 说明 |
|-------|----------|------|
| `openid` | `id`, `accountNo` | 账号唯一标识 |
| `profile` | `name`, `description` | 基本资料 |
| `email` | `email` | 邮箱 |
| `phone` | `phone` | 手机号 |
| `dept` | `deptId`, `deptName` | 所属部门 |

**组合规则**：取并集。例如 `scope=openid+email` → 返回 `{id, accountNo, email}`。  
**不传 scope** → 仅返回 `{accountNo}`。

> 如需自定义 Scope 或新增字段组合，联系 IAM 管理员配置。

---

## 5. 完整代码示例

### 5.1 Node.js（Express）

```javascript
const axios = require('axios');
const crypto = require('crypto');

const IAM_AUTHORIZE = 'https://iam.example.com/oauth/authorize';
const IAM_TOKEN     = 'https://iam.example.com/oauth/token';
const IAM_USERINFO  = 'https://iam.example.com/api/v1/auth/userinfo';
const IAM_REFRESH   = 'https://iam.example.com/api/v1/auth/refresh';

const CLIENT_ID     = process.env.IAM_CLIENT_ID;
const CLIENT_SECRET = process.env.IAM_CLIENT_SECRET;
const REDIRECT_URI  = process.env.IAM_REDIRECT_URI;

// ① 前端：重定向到 IAM 登录页
app.get('/auth/login', (req, res) => {
  const state = crypto.randomBytes(16).toString('hex');
  // 可将 state 存入 session 或 Redis 以便回调时校验
  const url = `${IAM_AUTHORIZE}?client_id=${CLIENT_ID}&redirect_uri=${REDIRECT_URI}&scope=openid+profile+email&state=${state}`;
  res.redirect(url);
});

// ② 回调：接收 code，换 token，查用户信息
app.get('/auth/callback', async (req, res) => {
  const { code, state } = req.query;
  // 校验 state ...

  try {
    // ③ code 换 token
    const { data } = await axios.post(IAM_TOKEN, {
      code, client_id: CLIENT_ID, client_secret: CLIENT_SECRET, grant_type: 'authorization_code'
    });
    const { accessToken, refreshToken, scope } = data.data;

    // ④ 获取账号信息
    const { data: userResp } = await axios.get(IAM_USERINFO, {
      headers: { Authorization: `Bearer ${accessToken}` }
    });
    const account = userResp.data;

    console.log('登录账号:', account); // { id, accountNo, name, email, description }
    // 业务系统自己的登录逻辑：写 session、种 cookie、跳转首页 等
    res.redirect('/');
  } catch (e) {
    res.status(500).send('登录失败');
  }
});
```

### 5.2 Python（Flask）

```python
import os, secrets, requests
from flask import Flask, request, redirect

IAM_AUTHORIZE = 'https://iam.example.com/oauth/authorize'
IAM_TOKEN     = 'https://iam.example.com/oauth/token'
IAM_USERINFO  = 'https://iam.example.com/api/v1/auth/userinfo'

CLIENT_ID     = os.environ['IAM_CLIENT_ID']
CLIENT_SECRET = os.environ['IAM_CLIENT_SECRET']
REDIRECT_URI  = os.environ['IAM_REDIRECT_URI']

app = Flask(__name__)

@app.route('/auth/login')
def auth_login():
    state = secrets.token_hex(16)
    url = (f'{IAM_AUTHORIZE}?client_id={CLIENT_ID}'
           f'&redirect_uri={REDIRECT_URI}'
           f'&scope=openid+profile+email'
           f'&state={state}')
    return redirect(url)

@app.route('/auth/callback')
def auth_callback():
    code = request.args.get('code')
    state = request.args.get('state')
    # 校验 state ...

    # code 换 token
    resp = requests.post(IAM_TOKEN, json={
        'code': code, 'client_id': CLIENT_ID,
        'client_secret': CLIENT_SECRET, 'grant_type': 'authorization_code'
    })
    token_data = resp.json()['data']
    access_token = token_data['accessToken']

    # 获取账号信息
    resp = requests.get(IAM_USERINFO, headers={
        'Authorization': f'Bearer {access_token}'
    })
    account = resp.json()['data']
    print('登录账号:', account)  # {'id': 1, 'accountNo': 'BIZ001', ...}

    return redirect('/')
```

### 5.3 Java（Spring Boot）

```java
// application.yml
iam:
  authorize-url: https://iam.example.com/oauth/authorize
  token-url: https://iam.example.com/oauth/token
  userinfo-url: https://iam.example.com/api/v1/auth/userinfo
  client-id: ${IAM_CLIENT_ID}
  client-secret: ${IAM_CLIENT_SECRET}
  redirect-uri: ${IAM_REDIRECT_URI}

// ① 跳转 IAM 登录页
@GetMapping("/auth/login")
public void login(HttpServletResponse response) {
    String state = UUID.randomUUID().toString().replace("-", "");
    String url = String.format(
        "%s?client_id=%s&redirect_uri=%s&scope=%s&state=%s",
        authorizeUrl, clientId, redirectUri, "openid+profile+email", state);
    response.sendRedirect(url);
}

// ② 回调 + ③ code换token + ④ 查用户
@GetMapping("/auth/callback")
public String callback(@RequestParam String code, @RequestParam String state) {
    // 校验 state ...

    // code 换 token
    var body = Map.of("code", code, "client_id", clientId,
        "client_secret", clientSecret, "grant_type", "authorization_code");
    var tokenResp = restTemplate.postForObject(tokenUrl, body, OAuthTokenResponse.class);
    String accessToken = tokenResp.getData().getAccessToken();

    // 获取账号信息
    var headers = new HttpHeaders();
    headers.setBearerAuth(accessToken);
    var userResp = restTemplate.exchange(userinfoUrl, HttpMethod.GET,
        new HttpEntity<>(headers), Map.class);
    Map<String, Object> account = (Map) userResp.getBody().get("data");

    // 业务登录逻辑...
    return "redirect:/";
}
```

---

## 6. 接口汇总

| 接口 | 方法 | 调用方 | 说明 |
|------|------|--------|------|
| `/oauth/authorize` | GET | **浏览器** | 授权登录页，拼接 `client_id`+`redirect_uri`+`scope`+`state` |
| `/oauth/token` | POST | **后端** | code 换 token，需 `client_secret` |
| `/api/v1/auth/userinfo` | GET | **后端** | 获取当前登录账号信息，Bearer token |
| `/api/v1/auth/refresh` | POST | **后端** | 刷新 `accessToken`，scope 自动继承 |

---

## 7. 接入自测

IAM 管理员完成注册后，用以下步骤验证接入是否正常。

### Step 1：浏览器访问授权页

```
http://localhost:8080/oauth/authorize?client_id=test_client&redirect_uri=http://localhost:5173/callback&scope=openid+profile+email&state=test123
```

应看到 IAM 独立登录页（非管理后台），输入测试账号密码。

### Step 2：检查回调 URL

登录成功后浏览器地址栏变为：

```
http://localhost:5173/callback?code=3c918ef9d5334150b876cbd420f49011&state=test123
```

确认 `state` 值一致，记录 `code`。

### Step 3：code 换 token

```bash
curl -X POST http://localhost:8080/oauth/token \
  -H "Content-Type: application/json" \
  -d '{"code":"<上一步的code>","client_id":"test_client","client_secret":"test_secret","grant_type":"authorization_code"}'
```

应返回 `accessToken`、`refreshToken`、`scope`。

### Step 4：获取账号信息

```bash
curl http://localhost:8080/api/v1/auth/userinfo \
  -H "Authorization: Bearer <上一步的accessToken>"
```

应返回 scope 对应的账号字段。

### Step 5：验证 scope 控制

不传 scope 重新走一遍流程（授权地址去掉 `scope` 参数），`/userinfo` 应仅返回 `{"accountNo":"..."}`。

---

## 8. 常见问题

**Q: 授权码(code)可以重复使用吗？**

不能。code 用完即标记为已使用，重复调用 `/oauth/token` 会返回 "授权码无效或已过期"。

**Q: accessToken 过期了怎么办？**

用 `refreshToken` 调 `/api/v1/auth/refresh` 换新 token。scope 自动继承，无需重新传。

**Q: scope 参数不传会怎样？**

`/userinfo` 仅返回 `accountNo`。需要更多字段时在授权地址中传入对应 scope。

**Q: 回调时 state 校验失败？**

拒绝本次请求。可能是 CSRF 攻击或业务系统自己丢失了 state（未存入 session）。

**Q: Token 校验失败返回什么？**

`/userinfo` 返回 HTTP 401：
```json
{ "code": 401, "message": "令牌无效或已过期", "data": null }
```

**Q: 账号被禁用后返回什么？**

`/userinfo` 返回 HTTP 403：
```json
{ "code": 403, "message": "账号已被禁用，请联系管理员", "data": null }
```
