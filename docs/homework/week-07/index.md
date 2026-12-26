# Week07 作业：Nacos 服务注册、服务发现与健康验证

课程：微服务实践  
姓名：唐飞宇  
学号：2412190607  
项目：宠物医院管理系统（微服务版）

## 一、实验目标

基于第 06 周已拆分的三个微服务（user-service、pet-service、appointment-service），在 `services/` 中接入 Nacos 服务注册与发现，并完成：

1. 三个微服务注册到 Nacos；
2. appointment-service 通过 DiscoveryClient 实时发现 user-service / pet-service 实例并完成跨服务 HTTP 调用；
3. 通过 Actuator 健康端点验证正常、下线、恢复场景；
4. 编写并执行冒烟测试脚本 `scripts/smoke-test.sh`。

Nacos 版本：v3.2.4（standalone 模式）。  
控制台端口：18080 → 容器内 8080。  
服务端 HTTP API：8848；gRPC：9848 / 9849。

---

## 二、任务 1：Nacos 注册服务

### 1. 部署配置

`services/compose.yaml` 中新增 Nacos 服务，并让三个业务服务通过 `depends_on` 等待 MySQL 和 Nacos 健康后再启动。

Nacos 关键配置：

- 镜像：`docker.1ms.run/nacos/nacos-server:v3.2.4`
- 模式：`MODE=standalone`
- 端口映射：
  - `18080:8080`：控制台
  - `8848:8848`：服务端 HTTP API（服务注册/发现使用）
  - `9848:9848`、`9849:9849`：gRPC
- 数据卷：`nacos-data:/home/nacos/data`
- 健康检查：`curl -f http://localhost:8080/`

首次启动后，通过 Nacos 3.x 初始化管理员接口初始化了管理员密码：

```bash
curl -X POST 'http://localhost:8848/nacos/v3/auth/user/admin' -d 'password=nacos123456'
