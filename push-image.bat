@echo off
chcp 65001 >nul
setlocal EnableExtensions

rem ============================================================
rem 打包并推送 Docker 镜像到 CNB 制品库
rem
rem 用法：
rem   push-image.bat                 构建并推送 latest + 版本号
rem   push-image.bat 1.0.1           指定版本标签
rem   push-image.bat --login         仅登录 CNB（需环境变量 CNB_TOKEN）
rem
rem 可选环境变量：
rem   CNB_REGISTRY   默认 docker.cnb.cool
rem   CNB_NAMESPACE  默认 gail_hu/hello-cnb
rem   IMAGE_NAME     默认 ai-study-site
rem   CNB_USER       登录用户名（默认 cnb）
rem   CNB_TOKEN      访问令牌（未登录时可自动登录）
rem ============================================================

cd /d "%~dp0"

if not defined CNB_REGISTRY set "CNB_REGISTRY=docker.cnb.cool"
if not defined CNB_NAMESPACE set "CNB_NAMESPACE=gail_hu/hello-cnb"
if not defined IMAGE_NAME set "IMAGE_NAME=ai-study-site"
if not defined CNB_USER set "CNB_USER=cnb"

set "VERSION=1.0.0"
set "DO_LOGIN_ONLY=0"

if "%~1"=="--login" (
  set "DO_LOGIN_ONLY=1"
) else if not "%~1"=="" (
  set "VERSION=%~1"
)

set "REMOTE_IMAGE=%CNB_REGISTRY%/%CNB_NAMESPACE%/%IMAGE_NAME%"
set "LOCAL_IMAGE=%IMAGE_NAME%:%VERSION%"

echo.
echo [info] 仓库: %REMOTE_IMAGE%
echo [info] 标签: %VERSION% / latest
echo.

where docker >nul 2>&1
if errorlevel 1 (
  echo [error] 未找到 docker 命令，请先安装并启动 Docker Desktop
  exit /b 1
)

call :ensure_login
if errorlevel 1 exit /b 1

if "%DO_LOGIN_ONLY%"=="1" (
  echo [ok] 仅登录完成
  exit /b 0
)

echo [info] 开始构建镜像...
docker build -t "%LOCAL_IMAGE%" -t "%IMAGE_NAME%:latest" .
if errorlevel 1 (
  echo [error] 镜像构建失败
  exit /b 1
)

echo [info] 打标签...
docker tag "%LOCAL_IMAGE%" "%REMOTE_IMAGE%:%VERSION%"
if errorlevel 1 (
  echo [error] 打标签失败
  exit /b 1
)
docker tag "%LOCAL_IMAGE%" "%REMOTE_IMAGE%:latest"
if errorlevel 1 (
  echo [error] 打标签失败
  exit /b 1
)

echo [info] 推送 %REMOTE_IMAGE%:%VERSION% ...
docker push "%REMOTE_IMAGE%:%VERSION%"
if errorlevel 1 (
  echo [error] 推送版本标签失败
  exit /b 1
)

echo [info] 推送 %REMOTE_IMAGE%:latest ...
docker push "%REMOTE_IMAGE%:latest"
if errorlevel 1 (
  echo [error] 推送 latest 失败
  exit /b 1
)

echo.
echo [ok] 推送完成
echo   %REMOTE_IMAGE%:%VERSION%
echo   %REMOTE_IMAGE%:latest
echo.
exit /b 0

:ensure_login
if defined CNB_TOKEN (
  echo [info] 使用 CNB_TOKEN 登录 %CNB_REGISTRY% ...
  echo %CNB_TOKEN%| docker login -u "%CNB_USER%" --password-stdin "%CNB_REGISTRY%"
  if errorlevel 1 (
    echo [error] CNB 登录失败，请检查 CNB_USER / CNB_TOKEN
    exit /b 1
  )
  exit /b 0
)

docker system info >nul 2>&1
if errorlevel 1 (
  echo [error] Docker 未就绪
  exit /b 1
)

echo [info] 未设置 CNB_TOKEN，将使用本机已有 docker login 凭据
echo        如需登录可执行：
echo          set CNB_TOKEN=你的令牌
echo          push-image.bat --login
echo        或：docker login -u cnb %CNB_REGISTRY%
exit /b 0
