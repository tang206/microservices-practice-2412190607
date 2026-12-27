# 安全与认证设计

## 认证流程

1. 用户调用 `POST /user/register` 注册，密码经 BCrypt 哈希后存入 `db_user.t_user`。
2. 用户调用 `POST /user/login`，服务校验用户名与 BCrypt 密码，签发 HS256 JWT（包含 userId、username、role）。
3. 客户端携带 `Authorization: Bearer <token>` 访问网关。
4. 网关 `AuthGlobalFilter` 校验 JWT：未携带/无效返回 401；角色不满足返回 403。
5. 校验通过后，网关向下游写入可信的 `X-Username`、`X-Role` 请求头，并先移除客户端伪造的同名头。

## 角色权限

| 角色 | 权限 |
|---|---|
| USER | 访问普通受保护接口，如 `/user/{id}`、`/pet/**`、`/appointment/**` |
| ADMIN | 可访问 `/user/admin/**` 管理接口 |

## 网关路由表

| 路由 id | 路径 | 目标服务 |
|---|---|---|
| user-service | `/user/**` | `lb://user-service` |
| pet-service | `/pet/**` | `lb://pet-service` |
| appointment-service | `/appointment/**` | `lb://appointment-service` |

公开路径：`/user/login`、`/user/register`、`/actuator/**`、`/api/health`。

## 防止绕过网关

网关是统一入口，客户端直接访问下游端口（8081/8082/8083）应被网络策略限制；下游通过网关注入的 `X-Username`、`X-Role` 识别身份，网关会覆盖客户端伪造值。生产环境建议下游仅在内网、不暴露宿主机端口，并校验内部鉴权头。
