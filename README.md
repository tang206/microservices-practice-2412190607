# microservices-practice-2412190607
课程：微服务实践
姓名：唐飞宇
学号：2412190607
用途：微服务课程作业仓库，存放每周作业文档与代码

# 宠物医院管理系统

## 项目目标和适用场景
### 项目目标
打造面向中小型社区宠物门诊的一体化数字化管理平台，解决传统诊所依靠纸质台账人工管理带来的预约冲突、病历丢失、库存不准、营收统计困难等痛点，实现预约、诊疗、处方、收费、库存、数据统计全流程线上化。项目采用**先单体、后微服务**的开发路线，用于完成本学期微服务架构课程实践。

### 适用场景
适用于单门店社区宠物诊所，支持宠物主人线上预约就诊，医生完成诊疗病历与处方开具，前台进行预约审核、排班管理、收费结算、药品库存管理与门诊经营数据统计。

## 主要用户角色、功能模块与系统能力
### 1. 宠物主人
注册登录，维护个人信息与多只宠物档案；浏览医生信息、值班时段，提交就诊预约；查看就医病历、复诊记录，查询缴费账单与历史消费记录。

### 2. 兽医医生
维护个人执业资料；查看当日预约列表；接诊时查阅宠物档案与历史病历辅助复诊；填写诊断信息，开具药品、检查项目处方。

### 3. 前台管理员
审核预约申请，自动校验医生时段，避免预约冲突；管理客户与宠物档案，配置医生可接诊时段；收费结算、药品出入库管理、库存余量监控；统计门诊订单量、接诊数量、营收总额等运营数据。

### 系统整体功能结构
```mermaid
flowchart TD
    A[宠物医院管理系统]-->B[用户&宠物档案模块]
    A-->C[医生排班与预约模块]
    A-->D[病历处方模块]
    A-->E[药品库存模块]
    A-->F[收费账单模块]
    A-->G[门诊数据统计模块]

    B-->B1[用户注册登录、权限控制]
    B-->B2[个人信息维护]
    B-->B3[宠物档案管理/疫苗/病史记录]

    C-->C1[医生信息/值班时段配置]
    C-->C2[线上预约提交]
    C-->C3[预约审核/时段冲突校验]
    C-->C4[预约状态管理与查询]

    D-->D1[新建诊疗病历]
    D-->D2[诊断方案录入]
    D-->D3[历史病历复诊查询]
    D-->D4[处方开具与存档]

    E-->E1[药品信息分类维护]
    E-->E2[药品出入库登记]
    E-->E3[库存查询/缺货预警]
    E-->E4[取药与消耗记录]

    F-->F1[处方自动生成账单]
    F-->F2[收费结算]
    F-->F3[账单与缴费记录持久化]

    G-->G1[日/月接诊、预约量统计]
    G-->G2[门诊营收数据统计可视化]
```

## 各模块详细功能

### 1.用户 & 宠物档案模块
用户注册、登录、身份权限控制；个人信息维护；宠物档案新增、编辑、删除，记录宠物品种、年龄、疫苗记录、既往病史。
### 2.医生排班与预约模块
医生基础信息维护；医生值班时段配置；宠物主人线上预约提交；前台预约审核；预约时段冲突校验；预约记录查询与状态变更。
### 3.病历处方模块
新建就诊病历；录入病情诊断、治疗方案；历史病历查询，支持复诊查阅；处方开具，添加药品、化验检查项目；处方存档管理。
### 4.药品库存模块
药品基础信息分类维护；药品入库、出库登记；库存余量查询；库存不足预警；取药登记、药品消耗记录。
### 5.收费账单模块
依据处方自动生成就诊账单；就诊收费结算；账单持久化保存；历史缴费记录、账单详情查询。
### 6.门诊数据统计模块
统计每日 / 月度接诊订单、预约量、门诊总收入；基础经营数据可视化查询。

## 核心功能完整流程
```mermaid
flowchart LR
    A[宠物主人登录系统] --> B[维护宠物档案，查看医生值班信息]
    B --> C[提交就诊预约申请]
    C --> D[前台审核预约，校验医生时段冲突]
    D -->|审核通过| E[预约生效，加入医生排班]
    D -->|审核驳回| Z[预约结束，用户重新预约]
    E --> F[就诊当日，医生查看当日预约列表]
    F --> G[医生接诊，调取宠物档案与历史病历]
    G --> H[填写诊断病历，开具药品/检查处方]
    H --> I[前台根据处方生成就诊账单]
    I --> J[宠物主人完成缴费]
    J --> K[系统扣减药品库存，前台登记取药]
    K --> L[病历归档，数据纳入门诊统计]
```

## 当前项目范围和暂不实现的内容

### 当前项目实现范围：
多角色权限管理、宠物档案管理、医生排班、在线预约与预约冲突校验、病历处方管理、药品库存管控、收费账单结算、缴费记录查询、门诊经营数据统计。
### 暂不实现内容：
宠物住院护理模块、宠物商品线上商城、多分院连锁管理、远程视频问诊、第三方支付对接、短信消息推送。

### 后续可扩展方向：认证、服务拆分、消息、事务、监控和部署
认证授权：接入 JWT 实现统一身份认证，完善 RBAC 角色权限控制，隔离三类用户的访问权限。
服务拆分：单体应用拆分为独立微服务，拆分为用户档案服务、预约排班服务、病历处方服务、药品库存服务、收费统计服务，服务独立开发部署。
消息队列：引入消息队列，实现预约审核通知、库存不足告警等异步消息推送。
事务控制：实现分布式事务，保障缴费和药品库存扣减的数据一致性，防止库存超扣、账目不一致。
服务监控：接入服务监控组件，采集接口请求、异常、吞吐量指标，实现服务健康监控。
容器部署：使用 Docker 打包各个微服务，完成容器化部署。

## SpringBoot工程创建、启动与接口测试
### 1. 项目说明
本次基于宠物医院管理系统，搭建Spring Boot单体工程，引入Spring Web和Actuator组件，实现简单Web接口，并且完成单元测试验证项目上下文正常加载。

### 2. 工程启动与接口访问
#### 启动命令
./mvnw.cmd spring-boot:run
项目启动成功，监听 8080 端口。

#### 接口 1：GET /api/hello
浏览器访问地址：http://localhost:8080/api/hello
返回内容：Pet Hospital Management System Running
#### 接口 2：GET /actuator/health
浏览器访问地址：http://localhost:8080/actuator/health
返回 JSON:{"groups":["liveness","readiness"],"status":"UP"}
#### 单元测试命令
./mvnw.cmd test

### 当前尚未实现的业务能力
预约管理、宠物档案、病历处方、药品库存、收费账单、门诊数据统计等业务模块暂未开发，仅完成基础 Web 与健康检查接口。


## Docker 容器化部署与 Compose 编排
### 1. 部署说明
使用 Docker 多阶段构建打包 SpringBoot 应用镜像，通过 docker-compose 编排应用服务与 MySQL 数据库，实现一键启动整套环境，数据持久化到 MySQL 容器。
文件说明
Dockerfile：应用镜像构建脚本
compose.yaml：服务编排配置，包含 pet-hospital 应用、mysql 数据库
.dockerignore：构建忽略文件
### 2. 构建与启停命令
```bash
# 构建镜像并启动服务
docker compose up -d --build
# 查看日志
docker compose logs -f
# 停止服务
docker compose down
```

### 3. 业务接口验证流程
项目未引入 Actuator 健康检查组件，使用GET /api/pets作为连通验证接口，验证服务是否正常运行。
测试顺序：连通校验 → 创建宠物 → 创建就诊记录 → 查询就诊记录。
```bash
# 连通验证
curl http://localhost:8080/api/pets

# 创建宠物档案
curl -X POST -H "Content-Type: application/json" -d '{
  "name":"旺财",
  "birthDate":"2024-05-01"
}' http://localhost:8080/api/pets

# 创建就诊记录
curl -X POST -H "Content-Type: application/json" -d '{
  "petId":1,
  "visitDate":"2026-10-24",
  "description":"感冒就诊"
}' http://localhost:8080/api/visits

# 查询该宠物全部就诊记录
curl http://localhost:8080/api/visits/pet/1
```
验证结果：接口调用成功，数据存入 MySQL，重启容器后数据不丢失，持久化生效。
---

## Nacos 服务注册与发现

### 1. 启动方式

```bash
cd services
docker compose up -d --build
Nacos 控制台：http://localhost:18080/
Nacos 服务端 API：http://localhost:8848
Nacos 初始管理员：nacos / password
···
2. 服务端口与数据库
服务	端口	数据库
user-service	8081	db_user
pet-service	8082	db_pet
appointment-service	8083	db_appointment
3. 服务注册
启动后进入 Nacos 控制台 → 服务管理 → 服务列表，可看到：

user-service

pet-service

appointment-service

每个服务健康实例数为 1。

4. 服务发现与跨服务调用
appointment-service 新增预约时，通过 DiscoveryClient.getInstances("user-service") 与 DiscoveryClient.getInstances("pet-service") 实时获取实例 IP:端口，使用 RestTemplate 调用 /user/{id} 与 /pet/{id} 校验后写入预约表。不缓存实例、不写死地址。

验证：

```bash
curl -X POST http://localhost:8081/user/add -H "Content-Type: application/json" -d '{"name":"张三","age":20}'
curl -X POST http://localhost:8082/pet/add -H "Content-Type: application/json" -d '{"petName":"旺财","type":"dog"}'
curl -X POST http://localhost:8083/appointment/add -H "Content-Type: application/json" -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T10:00:00"}'
```
返回 success 表示调用链路正常。

5. 健康检查
```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
```
返回 {"status":"UP"}。

6. 冒烟测试脚本
```bash
cd scripts
chmod +x smoke-test.sh
./smoke-test.sh
```
脚本检查 Nacos 控制台与三个服务健康端点，任一失败退出非 0。

7. 下线与恢复验证
```bash
docker stop pet-service
curl -X POST http://localhost:8083/appointment/add -H "Content-Type: application/json" -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T11:00:00"}'

docker start pet-service
sleep 10
curl -X POST http://localhost:8083/appointment/add -H "Content-Type: application/json" -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T12:00:00"}'
```
8. 配置说明
三个服务均通过环境变量读取 Nacos 配置：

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

## 网关测试账号

| 账号 | 密码 | 角色 | 说明 |
|---|---|---|---|
| user1 | 123456 | USER | 普通用户 |
| admin | 123456 | ADMIN | 管理员 |

网关入口：`http://localhost:8080`  
认证流程与路由表见 `docs/security.md`。

验证脚本：

```bash
./scripts/auth-test.sh
```
