# Week11 作业：异步消息

课程：微服务实践  
姓名：唐飞宇  
学号：2412190607  
项目：宠物医院管理系统

## 一、设计领域事件

选择“预约创建后发送通知”作为异步场景：

- 事件：`AppointmentCreatedEvent`
- 生产者：`appointment-service`
- 消费者：`user-service`
- Exchange：`pet.exchange`
- Queue：`pet.appointment.created.queue`
- Routing Key：`appointment.created`

流程：创建预约成功后发送事件，`user-service` 异步消费并记录通知日志。详细设计见 `docs/messaging.md`。

## 二、集成 RabbitMQ

### Compose

根目录 `compose.yaml` 增加：

```yaml
  rabbitmq:
    image: docker.1ms.run/rabbitmq:3.13-management
    container_name: rabbitmq
    restart: always
    ports:
      - "5672:5672"
      - "15672:15672"
    environment:
      RABBITMQ_DEFAULT_USER: guest
      RABBITMQ_DEFAULT_PASS: guest
```
user-service、appointment-service 增加 rabbitmq 依赖和连接配置。

### 生产者
appointment-service 中 RabbitConfig 定义 Exchange/Queue/Binding，AppointmentEventPublisher 在预约插入成功后发送消息；AppointmentServiceImpl 调用 eventPublisher.publishCreated(...)。

### 消费者
user-service 中 RabbitConfig 定义相同 Exchange/Queue/Binding，AppointmentCreatedListener 使用 @RabbitListener(queues = "pet.appointment.created.queue") 接收消息并打印日志。

### 失败处理
生产者发送 try/catch，记录 Failed to publish AppointmentCreatedEvent。

消费者处理 try/catch，记录异常。

开启 listener retry（3 次，间隔 2 秒）。

### 验证
触发预约：

```bash
curl -i -X POST http://localhost:8083/appointment/add \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T10:00:00"}'
```
返回 200 success。日志：

```bash
docker compose logs --tail=50 appointment-service | grep -i "Published AppointmentCreatedEvent"
docker compose logs --tail=50 user-service | grep -i "收到预约创建事件"
```
生产者和消费者日志均出现。

## 三、可观察证据
RabbitMQ 管理界面 http://localhost:15672（guest/guest）Queues 页面可见 pet.appointment.created.queue，状态 running。

生产者日志：Published AppointmentCreatedEvent: {userId=1, petId=1, ...}

消费者日志：[异步通知] 收到预约创建事件: {...}



## 四、测试
scripts/message-test.sh 触发一次预约创建，并检查生产者、消费者日志。

执行：

```bash
chmod +x scripts/message-test.sh
./scripts/message-test.sh
```
输出“异步消息流程验证通过”。
