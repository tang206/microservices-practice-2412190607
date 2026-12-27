# Week12 作业：应用扩容与验证

课程：微服务实践  
姓名：唐飞宇  
学号：2412190607  
项目：宠物医院管理系统

## 一、扩容方案

选择 `pet-service` 作为扩容对象：

- 职责：宠物档案管理，提供 `POST /pet/add` 创建宠物、`GET /pet/{id}` 查询宠物。
- 数据库：`db_pet.t_pet`，所有实例共享同一个 MySQL 数据库。
- 请求入口：网关 `http://localhost:8080/pet/**`，网关通过 `lb://pet-service` 路由。
- 三阶段：
  1. 单实例基线：`pet-service` 1 个实例，创建实验记录 id=2。
  2. 双实例运行：`--scale pet-service=2`，两个实例注册到 Nacos，网关分发请求。
  3. 停原实例 + 缩容：停掉 `pet-service-1`，剩余实例继续读写；最后缩容回 1 个实例。

## 二、多实例配置

`compose.yaml` 中 `pet-service` 去掉 `container_name` 和宿主机端口映射，只保留服务名，支持 `--scale`：

```yaml
  pet-service:
    build: ./services/pet-service
    restart: always
    depends_on:
      mysql:
        condition: service_healthy
      nacos-server:
        condition: service_healthy
    environment:
      SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/db_pet?...
      ...
```
扩容命令：

```bash
docker compose up -d --scale pet-service=2
```
docker compose ps 显示两个实例 pet-service-1、pet-service-2；Nacos 控制台 pet-service 健康实例数为 2。

两个实例共享同一个 db_pet 数据库，业务数据写入 MySQL，不依赖单实例内存。

## 三、扩容验证
### 1. 单实例基线
```bash
curl -X POST http://localhost:8080/pet/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"petName":"SCALE_TEST_20261228","type":"dog"}'
```
数据库查询得到 id=2，读回：

```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/pet/2
```
返回：

```json
{"id":2,"petName":"SCALE_TEST_20261228","type":"dog"}
```
### 2. 双实例运行
```bash
docker compose up -d --scale pet-service=2
```
连续请求网关 10 次后查看实例日志：

```bash
docker compose logs pet-service | grep "pet-service instance" | awk '{print $1}' | sort | uniq -c
```
结果：
14 pet-service-1
7  pet-service-2
两个实例都实际处理了网关请求。

### 3. 停止原实例
停止 pet-service-1 后，读回 id=2 仍然成功；再新建记录：

```bash
curl -X POST http://localhost:8080/pet/add \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"petName":"SCALE_TEST_AFTER_STOP","type":"cat"}'
```
数据库得到 id=3，读回正常：

```json
{"id":3,"petName":"SCALE_TEST_AFTER_STOP","type":"cat"}
```
### 4. 恢复并缩容
```bash
docker compose up -d --scale pet-service=1
```
缩容后读回 id=2 和 id=3，内容一致，数据未丢失。

脚本
scripts/scaling-test.sh 自动完成上述流程并在校验失败时退出非零。

执行：

```bash
chmod +x scripts/scaling-test.sh
./scripts/scaling-test.sh
```
输出“扩容验证全部通过”。

## 四、复盘说明
新增实例如何读取扩容前数据
两个 pet-service 实例连接同一个 MySQL db_pet 数据库，数据已持久化在 t_pet 表中。扩容后新增实例通过网关收到请求并查询同一数据库，因此能读到 id=2 等扩容前数据。

停止一个实例后为何仍能服务
两个实例注册在 Nacos 中，网关通过 lb://pet-service + LoadBalancer 获取健康实例列表。停掉一个实例后，Nacos 摘除该实例，请求自动路由到剩余健康实例。前提是剩余实例注册健康、网关能刷新实例列表。

数据库成为瓶颈时增加应用实例能否解决
不能。增加应用实例只分摊应用层请求，数据库连接数会增加，数据库本身仍是共享瓶颈。需要读写分离、分库分表、缓存等方案。

遇到的问题与关键配置
最初 pet-service 设置了 container_name 和固定宿主机端口 8082:8082，导致 --scale 时容器名/端口冲突，无法多实例。去掉 container_name 和固定端口映射后解决。另外 LoadBalancer 默认缓存会导致实例列表刷新延迟，已通过关闭缓存或等待刷新解决。
