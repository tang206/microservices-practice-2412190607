# Week09 作业：API 网关与认证授权

课程：微服务实践  
姓名：唐飞宇  
学号：2412190607  
项目：宠物医院管理系统

## 一、API Gateway

新建 `services/gateway-service`，Spring Cloud Gateway + Nacos discovery + LoadBalancer，端口 8080。

路由配置：

- `/user/**` → `lb://user-service`
- `/pet/**` → `lb://pet-service`
- `/appointment/**` → `lb://appointment-service`

健康入口：`GET http://localhost:8080/actuator/health`。

验证：

```bash
curl -i http://localhost:8080/actuator/health   # 200
curl -i http://localhost:8080/user/1             # 未登录 401；带 token 200
截图：screenshots/task1-gateway-health.png、screenshots/task1-gateway-route-user.png
```
## 二、认证服务
在 user-service 中实现：

POST /user/register：BCrypt 哈希密码，保存 username、role。

POST /user/login：校验 BCrypt 密码，签发 JWT（HS256，含 userId、username、role）。

角色：USER、ADMIN。

数据库 t_user 字段：username、password（BCrypt）、role。

验证：

```bash
curl -i -X POST http://localhost:8080/user/register -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"123456","name":"普通用户","role":"USER"}'

curl -i -X POST http://localhost:8080/user/login -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"123456"}'
```
登录返回 token + role。数据库查询密码为 $2a$10$... 哈希。


## 三、网关鉴权
网关新增 AuthGlobalFilter：

公开接口放行：/user/login、/user/register、/actuator/**。

未登录或 Token 无效：返回 401。

/user/admin/** 需要 ADMIN 角色，否则 403。

先移除客户端伪造的 X-Role、X-Username、X-User-Id，再写入 JWT 解析出的身份头。

下游通过网关转发，不直接暴露给客户端。

验证结果：

未登录 GET /user/1 → 401

普通用户 Token 访问 /user/1 → 200

普通用户访问 /user/admin/info → 403

ADMIN Token 访问 /user/admin/info → 200

伪造 X-Role: ADMIN 访问 /user/1 → 401

认证流程和路由表见 docs/security.md。

四、测试脚本
scripts/auth-test.sh 覆盖：未登录 401、登录拿 Token、带 Token 访问 200、普通用户访问管理接口 403、管理员访问 200、伪造身份头 401。

执行：

```bash
chmod +x scripts/auth-test.sh
./scripts/auth-test.sh
```
输出“鉴权测试全部通过”
