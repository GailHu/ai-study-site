#!/usr/bin/env bash
# ============================================================
# 打包并推送 Docker 镜像到 CNB 制品库
#
# 用法：
#   ./push-image.sh                 构建并推送 latest + 版本号
#   ./push-image.sh 1.0.1           指定版本标签
#   ./push-image.sh --login         仅登录 CNB（需环境变量 CNB_TOKEN）
#
# 可选环境变量：
#   CNB_REGISTRY   默认 docker.cnb.cool
#   CNB_NAMESPACE  默认 gail_hu/hello-cnb
#   IMAGE_NAME     默认 ai-study-site
#   CNB_USER       登录用户名（默认 cnb）
#   CNB_TOKEN      访问令牌（未登录时可自动登录）
# ============================================================

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

CNB_REGISTRY="${CNB_REGISTRY:-docker.cnb.cool}"
CNB_NAMESPACE="${CNB_NAMESPACE:-gail_hu/hello-cnb}"
IMAGE_NAME="${IMAGE_NAME:-ai-study-site}"
CNB_USER="${CNB_USER:-cnb}"
VERSION="1.0.0"
DO_LOGIN_ONLY=0

if [[ "${1:-}" == "--login" ]]; then
  DO_LOGIN_ONLY=1
elif [[ -n "${1:-}" ]]; then
  VERSION="$1"
fi

REMOTE_IMAGE="${CNB_REGISTRY}/${CNB_NAMESPACE}/${IMAGE_NAME}"
LOCAL_IMAGE="${IMAGE_NAME}:${VERSION}"

echo
echo "[info] 仓库: ${REMOTE_IMAGE}"
echo "[info] 标签: ${VERSION} / latest"
echo

if ! command -v docker >/dev/null 2>&1; then
  echo "[error] 未找到 docker 命令，请先安装并启动 Docker"
  exit 1
fi

ensure_login() {
  if [[ -n "${CNB_TOKEN:-}" ]]; then
    echo "[info] 使用 CNB_TOKEN 登录 ${CNB_REGISTRY} ..."
    echo "${CNB_TOKEN}" | docker login -u "${CNB_USER}" --password-stdin "${CNB_REGISTRY}"
    return 0
  fi

  if ! docker system info >/dev/null 2>&1; then
    echo "[error] Docker 未就绪"
    exit 1
  fi

  echo "[info] 未设置 CNB_TOKEN，将使用本机已有 docker login 凭据"
  echo "       如需登录可执行："
  echo "         export CNB_TOKEN=你的令牌"
  echo "         ./push-image.sh --login"
  echo "       或：docker login -u cnb ${CNB_REGISTRY}"
}

ensure_login

if [[ "${DO_LOGIN_ONLY}" -eq 1 ]]; then
  echo "[ok] 仅登录完成"
  exit 0
fi

echo "[info] 开始构建镜像..."
docker build -t "${LOCAL_IMAGE}" -t "${IMAGE_NAME}:latest" .

echo "[info] 打标签..."
docker tag "${LOCAL_IMAGE}" "${REMOTE_IMAGE}:${VERSION}"
docker tag "${LOCAL_IMAGE}" "${REMOTE_IMAGE}:latest"

echo "[info] 推送 ${REMOTE_IMAGE}:${VERSION} ..."
docker push "${REMOTE_IMAGE}:${VERSION}"

echo "[info] 推送 ${REMOTE_IMAGE}:latest ..."
docker push "${REMOTE_IMAGE}:latest"

echo
echo "[ok] 推送完成"
echo "  ${REMOTE_IMAGE}:${VERSION}"
echo "  ${REMOTE_IMAGE}:latest"
echo
