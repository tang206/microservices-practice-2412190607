# 服务通信设计

## 跨服务业务流程

选择“创建预约”流程：`appointment-service` 新增预约时，需先校验用户存在、宠物存在，全部通过后才写入预约表。

## 调用链路

```mermaid
flowchart LR
    Client[客户端] -->|POST /appointment/add| A[appointment-service:8083]
    A -->|OpenFeign GET /user/{id}| B[user-service:8081]
    A -->|OpenFeign GET /pet/{id}| C[pet-service:8082 多实例]
    B --> DB1[(db_user)]
    C --> DB2[(db_pet)]
    A --> DB3[(db_appointment)]
```
## 调用方 / 被调用方 / 接口
调用方	被调用方	接口	说明
appointment-service	user-service	GET /user/{id}	校验用户
appointment-service	pet-service	GET /pet/{id}	校验宠物
## 关键结论
调用方通过 OpenFeign 服务名 user-service、pet-service 发起调用，不写死 IP。
pet-service 启动 2 个实例，由 Spring Cloud LoadBalancer 分发。
依赖不可用时返回清晰 JSON 错误，不误判为成功。
