#!/usr/bin/env bash
set -e

BASE=http://localhost:8080
MYSQL="docker compose exec -T mysql mysql -uroot -proot123456 -N -e"

TOKEN=$(curl -s -X POST "$BASE/user/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"123456"}' \
  | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
[ -n "$TOKEN" ] || { echo "登录失败"; exit 1; }

echo "== 1. 单实例基线 =="
docker compose up -d --scale pet-service=1 >/dev/null
sleep 12

curl -s -X POST "$BASE/pet/add" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"petName":"SCALE_TEST_BASE","type":"dog"}'
echo

PET_ID=$($MYSQL "SELECT id FROM db_pet.t_pet WHERE pet_name='SCALE_TEST_BASE' ORDER BY id DESC LIMIT 1;" | tr -d '\r')
[ -n "$PET_ID" ] || { echo "未找到基线宠物 id"; exit 1; }
echo "基线宠物 id=$PET_ID"

READ=$(curl -s -H "Authorization: Bearer $TOKEN" "$BASE/pet/$PET_ID")
echo "基线读取: $READ"
echo "$READ" | grep -q "SCALE_TEST_BASE" || { echo "基线读回失败"; exit 1; }

echo "== 2. 双实例运行 =="
docker compose up -d --scale pet-service=2 >/dev/null
sleep 15

for i in $(seq 1 10); do
  curl -s -H "Authorization: Bearer $TOKEN" "$BASE/pet/$PET_ID" >/dev/null
done

COUNT=$(docker compose logs pet-service | grep "pet-service instance" | awk '{print $1}' | sort -u | wc -l)
echo "处理请求的实例数: $COUNT"
[ "$COUNT" -ge 2 ] || { echo "请求未分发到两个实例"; exit 1; }

echo "== 3. 停止原实例 =="
ORIG_ID=$(docker compose ps -q pet-service | head -1)
docker stop "$ORIG_ID" >/dev/null
sleep 12

READ2=$(curl -s -H "Authorization: Bearer $TOKEN" "$BASE/pet/$PET_ID")
echo "停原实例后读取: $READ2"
echo "$READ2" | grep -q "SCALE_TEST_BASE" || { echo "停原实例后读回失败"; exit 1; }

curl -s -X POST "$BASE/pet/add" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"petName":"SCALE_TEST_AFTER_STOP","type":"cat"}'
echo

NEW_ID=$($MYSQL "SELECT id FROM db_pet.t_pet WHERE pet_name='SCALE_TEST_AFTER_STOP' ORDER BY id DESC LIMIT 1;" | tr -d '\r')
READ_NEW=$(curl -s -H "Authorization: Bearer $TOKEN" "$BASE/pet/$NEW_ID")
echo "新记录读取: $READ_NEW"
echo "$READ_NEW" | grep -q "SCALE_TEST_AFTER_STOP" || { echo "停原实例后新记录读回失败"; exit 1; }

echo "== 4. 恢复并缩容 =="
docker compose up -d --scale pet-service=1 >/dev/null
sleep 12

READ3=$(curl -s -H "Authorization: Bearer $TOKEN" "$BASE/pet/$PET_ID")
READ4=$(curl -s -H "Authorization: Bearer $TOKEN" "$BASE/pet/$NEW_ID")
echo "缩容后旧记录: $READ3"
echo "缩容后新记录: $READ4"
echo "$READ3" | grep -q "SCALE_TEST_BASE" || { echo "缩容后旧记录读回失败"; exit 1; }
echo "$READ4" | grep -q "SCALE_TEST_AFTER_STOP" || { echo "缩容后新记录读回失败"; exit 1; }

echo "== 扩容验证全部通过 =="