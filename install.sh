#!/bin/sh
# Foundry 管理平台 - 一键安装/部署脚本
# 用法: ./install.sh [start|stop|restart|status|logs]

set -e
APP_NAME="foundry-app"
COMPOSE="docker compose"

do_init() {
  echo "==> 初始化配置"
  if [ ! -f .env ]; then
    cp .env.example .env
    # 生成随机密码
    PWD=$(openssl rand -base64 18 | tr -d '/+=' | head -c 20)
    if [ "$(uname)" = "Darwin" ]; then
      sed -i '' "s/change-me-please/$PWD/g" .env
    else
      sed -i "s/change-me-please/$PWD/g" .env
    fi
    DB_NAME_VAL=$(grep '^DB_NAME=' .env | cut -d= -f2)
    if [ -n "$DB_NAME_VAL" ] && [ "$DB_NAME_VAL" != "web_admin" ]; then
      if [ "$(uname)" = "Darwin" ]; then
        sed -i '' "s/web_admin/$DB_NAME_VAL/g" .env
      else
        sed -i "s/web_admin/$DB_NAME_VAL/g" .env
      fi
    fi
    echo "已生成 .env，数据库密码: $PWD  （请妥善保存）"
  else
    echo ".env 已存在，跳过生成"
  fi
  echo "==> 构建 JAR"
  if command -v mvn >/dev/null 2>&1; then
    mvn -q clean package -DskipTests
  else
    echo "未安装 Maven，请先执行 mvn clean package -DskipTests；或使用预编译 JAR"
    exit 1
  fi
  echo "==> 启动容器"
  $COMPOSE up -d --build
  echo "完成。访问 http://localhost:${SERVER_PORT:-8080}"
}

case "$1" in
  init)   do_init ;;
  start)  $COMPOSE up -d ;;
  stop)   $COMPOSE down ;;
  restart) $COMPOSE restart ;;
  status) $COMPOSE ps ;;
  logs)   $COMPOSE logs -f app ;;
  *)
    echo "用法: $0 {init|start|stop|restart|status|logs}"
    echo "  init   - 首次安装（生成.env、构建JAR、启动）"
    echo "  start  - 启动服务"
    echo "  stop   - 停止服务"
    echo "  restart- 重启服务"
    echo "  status - 查看状态"
    echo "  logs   - 查看日志"
    exit 1 ;;
esac
