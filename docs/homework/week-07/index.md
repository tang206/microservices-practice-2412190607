# Week07 作业：Nacos 服务注册、服务发现与健康验证

课程：微服务实践  
姓名：唐飞宇  
学号：2412190607  
项目：宠物医院管理系统

## 一、实验目标

在 `services/` 微服务工程中接入 Nacos，完成三个微服务注册、基于 DiscoveryClient 的服务间调用、Actuator 健康验证与 smoke-test 脚本验证。

Nacos 版本：v3.2.4（standalone）  
控制台：http://localhost:18080/  
服务端 API：8848；gRPC：9848/9849

---

## 二、任务 1：Nacos 注册服务

### 配置说明

- `services/compose.yaml` 新增 `nacos-server:v3.2.4`，端口映射 `18080:8080`（控制台）、`8848:8848`、`9848:9848`、`9849:9849`。
- Nacos 数据卷 `nacos-data` 持久化。
- 为 MySQL、Nacos 增加 healthcheck，三个业务服务通过 `depends_on` 等待健康后启动。
- 首次启动后初始化管理员密码：`nacos / nacos123456`。
- 三个服务 `application.yml` 使用环境变量读取 Nacos 配置：

```yaml
spring:
  application:
    name: user-service
  cloud:
    nacos:
      discovery:
        server-addr: ${NACOS_SERVER_ADDR:nacos-server:8848}
        username: ${NACOS_USERNAME:nacos}
        password: ${NACOS_PASSWORD:nacos123456}
        group: ${NACOS_GROUP:DEFAULT_GROUP}
```
### 注册验证
启动：

```bash
cd services
docker compose up -d --build
docker compose ps -a 显示 mysql、nacos-server healthy，三个服务 Up。
```
日志出现：
nacos registry, DEFAULT_GROUP user-service 172.20.0.5:8081 register finished
Nacos 控制台 → 服务管理 → 服务列表：

服务名	分组	健康实例数
user-service	DEFAULT_GROUP	1
pet-service	DEFAULT_GROUP	1
appointment-service	DEFAULT_GROUP	1

## 三、任务 2：服务发现与跨服务调用
### 业务流程
新增预约：appointment-service 校验 userId 与 petId 存在后写入预约表。

### 实现方式
AppointmentServiceImpl 每次调用实时通过 DiscoveryClient.getInstances() 获取实例，不缓存、不写死地址，使用实例 host:port 拼 URL 调 RestTemplate：

```java
List<ServiceInstance> users = discoveryClient.getInstances("user-service");
if (users == null || users.isEmpty()) throw new RuntimeException("user-service 无可用实例");
ServiceInstance user = users.get(0);
String userUrl = "http://" + user.getHost() + ":" + user.getPort() + "/user/" + appointment.getUserId();
restTemplate.getForObject(userUrl, String.class);

List<ServiceInstance> pets = discoveryClient.getInstances("pet-service");
if (pets == null || pets.isEmpty()) throw new RuntimeException("pet-service 无可用实例");
ServiceInstance pet = pets.get(0);
String petUrl = "http://" + pet.getHost() + ":" + pet.getPort() + "/pet/" + appointment.getPetId();
restTemplate.getForObject(petUrl, String.class);
user-service 提供 GET /user/{id}，pet-service 提供 GET /pet/{id}。
```
### 调用验证
正常：

```bash
curl -X POST http://localhost:8081/user/add -H "Content-Type: application/json" -d '{"name":"张三","age":20}'
curl -X POST http://localhost:8082/pet/add -H "Content-Type: application/json" -d '{"petName":"旺财","type":"dog"}'
curl -X POST http://localhost:8083/appointment/add -H "Content-Type: application/json" -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T10:00:00"}'
```
三条均返回 HTTP 200 / success。

下线失败：

```bash
docker stop pet-service
curl -i -X POST http://localhost:8083/appointment/add -H "Content-Type: application/json" -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T11:00:00"}'
返回 HTTP 500，说明 getInstances("pet-service") 取不到实例，没有使用旧地址。
```
恢复成功：

```bash
docker start pet-service
sleep 10
curl -i -X POST http://localhost:8083/appointment/add -H "Content-Type: application/json" -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T12:00:00"}'
```
恢复 HTTP 200。

调用次数统计：

```bash
for i in $(seq 1 50); do
  curl -s -o /dev/null -w "%{http_code}\n" -X POST http://localhost:8083/appointment/add \
    -H "Content-Type: application/json" \
    -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T12:00:00"}'
done | sort | uniq -c
```
结果：50 200。

## 四、任务 3：健康状态、下线与恢复
配置
三个服务 pom.xml 加入 actuator，application.yml 暴露 health：

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health
```
验证
正常：

```bash
curl -i http://localhost:8081/actuator/health
curl -i http://localhost:8082/actuator/health
curl -i http://localhost:8083/actuator/health
均返回 HTTP/1.1 200，{"status":"UP"}。
```
下线：

```bash
docker stop pet-service
curl -i http://localhost:8082/actuator/health
连接失败；Nacos 控制台 pet-service 健康实例变为 0/被摘除。
```
恢复：

```bash
docker start pet-service
sleep 10
curl -i http://localhost:8082/actuator/health
```
恢复 200 与 UP；Nacos 控制台健康实例恢复 1。


## 五、任务 4：验证脚本
脚本
scripts/smoke-test.sh

```bash
#!/usr/bin/env bash
set -e

NACOS_CONSOLE="${NACOS_CONSOLE:-http://localhost:18080/}"
SERVICES=(
  "http://localhost:8081/actuator/health"
  "http://localhost:8082/actuator/health"
  "http://localhost:8083/actuator/health"
)

echo "== 检查 Nacos 控制台 =="
curl -fsS -o /dev/null "$NACOS_CONSOLE" || { echo "Nacos 控制台不可用"; exit 1; }

for url in "${SERVICES[@]}"; do
  echo "== 检查 $url =="
  curl -fsS "$url" | grep -q '"status":"UP"' || { echo "健康检查失败: $url"; exit 1; }
done

echo "全部检查通过"
```
执行
```bash
cd scripts
chmod +x smoke-test.sh
./smoke-test.sh
```
输出：

```text
== 检查 Nacos 控制台 ==
== 检查 http://localhost:8081/actuator/health ==
== 检查 http://localhost:8082/actuator/health ==
== 检查 http://localhost:8083/actuator/health ==
全部检查通过
```
退出码 0。停止 pet-service 后再执行，输出健康检查失败并退出非 0；恢复后再次通过。
