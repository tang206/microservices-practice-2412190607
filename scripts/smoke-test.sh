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