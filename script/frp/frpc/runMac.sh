#!/bin/bash
set -Eeuo pipefail

# ================= 配置区域 =================

REMOTE_HOST="tech-innovate.cn"
REMOTE_USER="root"
REMOTE_PORT="22"
SSH_KEY="$HOME/.ssh/id_ed25519"

# SSH 配置中的服务器别名
REMOTE="${REMOTE_USER}@${REMOTE_HOST}"

# 远程 Nginx 配置文件
REMOTE_CONF="/etc/nginx/conf.d/zainTest.conf"

# 本地 frpc 配置
FRPC_BIN="./mac/frpc_darwin_arm64"
FRPC_CONFIG="./mac/frpc.toml"

echo "========== 切换到mac网络 =========="

# 1. 修改远程 Nginx 配置
echo "[1/3] 修改远程 Nginx 配置..."

ssh -i "$SSH_KEY" -p "$REMOTE_PORT" "$REMOTE" "bash -s -- '$REMOTE_CONF'" <<'REMOTE_SCRIPT'
set -Eeuo pipefail

CONF="$1"
NGINX_BIN="/usr/sbin/nginx"

if [ ! -f "$CONF" ]; then
    echo "配置文件不存在: $CONF"
    exit 1
fi

# 检查配置是否存在（无论是否注释）
grep -Eq '^[[:space:]]*(#[[:space:]]*)?server 127\.0\.0\.1:18080 max_fails=3 fail_timeout=10s;' "$CONF" || {
    echo "未找到 18080 配置"
    exit 1
}

grep -Eq '^[[:space:]]*(#[[:space:]]*)?server 127\.0\.0\.1:18081 max_fails=3 fail_timeout=10s;' "$CONF" || {
    echo "未找到 18081 配置"
    exit 1
}

# 备份
BACKUP="${CONF}.bak.$(date +%Y%m%d%H%M%S)"
cp -p "$CONF" "$BACKUP"

rollback() {
    echo "操作失败，正在恢复 Nginx 配置..."
    cp -p "$BACKUP" "$CONF"
    "$NGINX_BIN" -t
    "$NGINX_BIN" -s reload
    echo "配置已恢复"
}

# 18080：启用状态则注释
sed -i -E \
'/^[[:space:]]*server 127\.0\.0\.1:18080 max_fails=3 fail_timeout=10s;/s/^([[:space:]]*)server/\1# server/' \
"$CONF"

# 18081：注释状态则取消注释
sed -i -E \
'/^[[:space:]]*#[[:space:]]*server 127\.0\.0\.1:18081 max_fails=3 fail_timeout=10s;/s/^([[:space:]]*)#[[:space:]]*server/\1server/' \
"$CONF"

# 验证最终状态
if grep -Eq '^[[:space:]]*server 127\.0\.0\.1:18080 max_fails=3 fail_timeout=10s;' "$CONF"; then
    echo "18080 仍然处于启用状态"
    rollback
    exit 1
fi

if ! grep -Eq '^[[:space:]]*server 127\.0\.0\.1:18081 max_fails=3 fail_timeout=10s;' "$CONF"; then
    echo "18081 未成功启用"
    rollback
    exit 1
fi

# 检查 Nginx
if ! "$NGINX_BIN" -t; then
    rollback
    exit 1
fi

# 重载 Nginx
if ! "$NGINX_BIN" -s reload; then
    rollback
    exit 1
fi

echo "Nginx 切换成功"
echo "备份文件: $BACKUP"
REMOTE_SCRIPT

echo "[2/3] Nginx 切换完成"

# 3. 启动 frpc
echo "[3/3] 启动 frpc..."

if [ ! -x "$FRPC_BIN" ]; then
    echo "frpc 不存在: $FRPC_BIN"
    exit 1
fi

if [ ! -f "$FRPC_CONFIG" ]; then
    echo "frpc 配置不存在: $FRPC_CONFIG"
    exit 1
fi

exec "$FRPC_BIN" -c "$FRPC_CONFIG"
