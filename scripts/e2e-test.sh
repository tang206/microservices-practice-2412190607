#!/usr/bin/env bash
set -e

echo "== 检查健康 =="
curl -fsS http://localhost:8081/actuator/health | grep -q '"status":"UP"'
curl -fsS http://localhost:8083/actuator/health | grep -q '"status":"UP"'
echo "OK"

echo "== 正常预约（OpenFeign 跨服务） =="
curl -fsS -X POST http://localhost:8083/appointment/add \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T10:00:00"}'
echo

echo "== 模拟依赖不可用 =="
docker compose stop pet-service > /dev/null
sleep 3
set +e
CODE=$(curl -s -o /tmp/appt.out -w "%{http_code}" -X POST http://localhost:8083/appointment/add \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T11:00:00"}')
set -e
echo "状态码: $CODE"
cat /tmp/appt.out; echo
[ "$CODE" != "200" ] || { echo "预期失败但返回 200"; exit 1; }

echo "== 恢复 pet-service =="
docker compose start pet-service > /dev/null
sleep 10
curl -fsS -X POST http://localhost:8083/appointment/add \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T12:00:00"}'
echo

echo "== 负载均衡：连续 10 次 =="
for i in $(seq 1 10); do
  curl -fsS -o /dev/null -w "%{http_code} " -X POST http://localhost:8083/appointment/add \
    -H "Content-Type: application/json" \
    -d '{"userId":1,"petId":1,"appointTime":"2026-12-30T12:00:00"}'
done
echo
echo "全流程通过"