# Week08 作业：服务通信与负载均衡

课程：微服务实践  
姓名：唐飞宇  
学号：2412190607  
项目：宠物医院管理系统

## 一、选择跨服务业务流程

选择“创建预约”：`appointment-service` 需调用 `user-service` 校验用户、调用 `pet-service` 校验宠物，均通过后写入预约表。链路图见 `docs/service-communication.md`。

## 二、使用 OpenFeign

### 配置

- `appointment-service` 引入 `spring-cloud-starter-openfeign` 和 `spring-cloud-starter-loadbalancer`，使用 Spring Cloud BOM 2021.0.5 管理版本。
- 启动类添加 `@EnableFeignClients`。
- 定义客户端：

```java
@FeignClient(name = "user-service", path = "/user")
public interface UserClient {
    @GetMapping("/{id}")
    String getUser(@PathVariable("id") Long id);
}

@FeignClient(name = "pet-service", path = "/pet")
public interface PetClient {
    @GetMapping("/{id}")
    String getPet(@PathVariable("id") Long id);
}
```
### 调用与失败处理
AppointmentServiceImpl 注入 UserClient、PetClient，调用失败时抛出明确错误，由 GlobalExceptionHandler 返回 JSON：

```json
{"code":500,"message":"pet-service 调用失败: ..."}
```
验证
```bash
curl -X POST http://localhost:8083/appointment/add \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T10:00:00"}'
```
返回 success。停 pet-service 后再调返回 500 且 message 明确说明无可用实例；恢复后重新成功。

## 三、负载均衡验证
### 多实例配置
根目录 compose.yaml 中 pet-service 去掉 container_name 和固定宿主机端口，支持：

```bash
docker compose up -d --build --scale pet-service=2
docker compose ps 可见 pet-service-1、pet-service-2 两个实例。Nacos 控制台 pet-service 健康实例数为 2。
```
### 实例标识日志
PetController 输出：
pet-service instance [hostname:8082] query pet id=1
连续调用预约接口后统计：

```bash
docker compose logs pet-service | grep "pet-service instance" | awk '{print $1}' | sort | uniq -c
```
结果两个实例均有请求记录，证明 LoadBalancer 实际分发到两个实例。
为避免缓存导致只命中一个实例，在 appointment-service/application.yml 添加：
```yaml
spring:
  cloud:
    loadbalancer:
      cache:
        enabled: false
```

## 四、测试
脚本
根目录 scripts/e2e-test.sh 覆盖：健康检查 → 正常预约 → 停 pet-service 验证失败 → 恢复 → 负载均衡连续调用。

执行：

```bash
./scripts/e2e-test.sh
```
结果输出“全流程通过”。依赖不可用时返回：

```json
{"code":500,"message":"pet-service 调用失败: [503] ... Load balancer does not contain an instance for the service pet-service"}
```
依赖恢复后重新成功。说明：调用超时后结果可能未知（服务端可能已处理），脚本中通过停实例场景验证不会误判为成功。
