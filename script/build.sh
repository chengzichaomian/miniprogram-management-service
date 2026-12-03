#!/usr/bin/env bash
# ---------------------------------------------------------------------------
# Zekun 小程序管理平台 · 一键构建脚本
#
# 产物：
#   zekun-server/target/zekun-server-1.0.0-SNAPSHOT.jar
#   zekun-app/target/zekun-app-1.0.0-SNAPSHOT.jar
#   zekun-app/src/main/vue/dist/           （前端静态资源）
#
# 用法：
#   bash script/build.sh            # 构建后端 + 前端
#   bash script/build.sh backend    # 只构建后端
#   bash script/build.sh frontend   # 只构建前端
# ---------------------------------------------------------------------------
set -euo pipefail

ROOT_DIR=$(cd "$(dirname "$0")/.." && pwd)
MODULE=${1:-all}

build_backend() {
  echo ">>> 构建后端（Maven）"
  cd "$ROOT_DIR"
  mvn -B -DskipTests clean package
  echo ">>> 后端产物："
  ls -1 zekun-server/target/*.jar zekun-app/target/*.jar
}

build_frontend() {
  echo ">>> 构建前端（Vue 3 + vue-cli-service）"
  VUE_DIR="$ROOT_DIR/zekun-app/src/main/vue"
  cd "$VUE_DIR"
  if [ ! -d node_modules ]; then
    npm install
  fi
  npm run build
  echo ">>> 前端产物：$VUE_DIR/dist"
}

case "$MODULE" in
  backend)  build_backend ;;
  frontend) build_frontend ;;
  all)      build_backend; build_frontend ;;
  *)        echo "未知参数：$MODULE（可选 backend / frontend / all）"; exit 1 ;;
esac

echo ">>> 构建完成"
