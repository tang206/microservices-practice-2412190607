# 异步消息设计

## 领域事件

- 事件名称：`AppointmentCreatedEvent`
- 生产者服务：`appointment-service`
- 消费者服务：`user-service`
- Exchange：`pet.exchange`
- Queue：`pet.appointment.created.queue`
- Routing Key：`appointment.created`

## 业务流程

1. 客户端调用 `POST /appointment/add`。
2. `appointment-service` 通过 OpenFeign 校验用户和宠物。
3. 预约记录写入 `db_appointment.t_appointment`。
4. `appointment-service` 发送 `AppointmentCreatedEvent` 到 RabbitMQ。
5. `user-service` 监听队列 `pet.appointment.created.queue`，收到事件后记录异步通知日志。

## 消息 JSON 示例

```json
{
  "appointmentId": 1,
  "userId": 1,
  "petId": 1,
  "appointTime": "2026-12-30T10:00:00",
  "createdAt": 1798401262162
}
```
## RabbitMQ 配置
镜像：rabbitmq:3.13-management

端口：5672（AMQP）、15672（管理界面）

默认账号：guest / guest

Exchange 类型：Topic

## 可靠性处理
生产者发送消息使用 RabbitTemplate.convertAndSend，异常捕获并记录日志。

消费者 @RabbitListener 监听队列，处理异常捕获并记录日志。

spring.rabbitmq.listener.simple.retry 开启重试（3 次，间隔 2 秒）。

队列为 durable，Exchange 为 durable。
