#!/usr/bin/env bash
set -e

echo "== 1. 触发预约创建（发送消息） =="
curl -fsS -X POST http://localhost:8083/appointment/add \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T10:00:00"}'
echo

sleep 3

echo "== 2. 生产者日志 =="
docker compose logs --tail=20 appointment-service | grep -i "Published AppointmentCreatedEvent" || {
  echo "未找到生产者日志"; exit 1;
}

echo "== 3. 消费者日志 =="
docker compose logs --tail=20 user-service | grep -i "收到预约创建事件" || {
  echo "未找到消费者日志"; exit 1;
}

echo "== 异步消息流程验证通过 =="