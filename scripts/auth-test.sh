#!/usr/bin/env bash
set -e

BASE=http://localhost:8080

echo "== 1. 未登录访问受保护接口（预期 401） =="
CODE=$(curl -s -o /tmp/r1.out -w "%{http_code}" "$BASE/user/1")
cat /tmp/r1.out; echo
[ "$CODE" = "401" ] || { echo "预期 401，实际 $CODE"; exit 1; }

echo "== 2. 登录普通用户拿 Token =="
USER_TOKEN=$(curl -s -X POST "$BASE/user/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"123456"}' \
  | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
[ -n "$USER_TOKEN" ] || { echo "未拿到 user token"; exit 1; }
echo "user token ok"

echo "== 3. 携带 Token 访问受保护接口（预期 200） =="
CODE=$(curl -s -o /tmp/r2.out -w "%{http_code}" \
  -H "Authorization: Bearer $USER_TOKEN" "$BASE/user/1")
[ "$CODE" = "200" ] || { echo "预期 200，实际 $CODE"; exit 1; }
echo "200 ok"

echo "== 4. 普通用户访问管理接口（预期 403） =="
CODE=$(curl -s -o /tmp/r3.out -w "%{http_code}" \
  -H "Authorization: Bearer $USER_TOKEN" "$BASE/user/admin/info")
cat /tmp/r3.out; echo
[ "$CODE" = "403" ] || { echo "预期 403，实际 $CODE"; exit 1; }

echo "== 5. 管理员登录并访问管理接口（预期 200） =="
ADMIN_TOKEN=$(curl -s -X POST "$BASE/user/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}' \
  | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
CODE=$(curl -s -o /tmp/r4.out -w "%{http_code}" \
  -H "Authorization: Bearer $ADMIN_TOKEN" "$BASE/user/admin/info")
cat /tmp/r4.out; echo
[ "$CODE" = "200" ] || { echo "预期 200，实际 $CODE"; exit 1; }

echo "== 6. 伪造身份请求头（预期 401） =="
CODE=$(curl -s -o /tmp/r5.out -w "%{http_code}" \
  -H "X-Role: ADMIN" -H "X-Username: admin" "$BASE/user/1")
cat /tmp/r5.out; echo
[ "$CODE" = "401" ] || { echo "预期 401，实际 $CODE"; exit 1; }

echo "== 鉴权测试全部通过 =="