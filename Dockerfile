# Foundry 管理平台 - 运行环境
FROM eclipse-temurin:25-jre-alpine

LABEL maintainer="Foundry" description="Foundry Boot admin scaffold"

ENV TZ=Asia/Shanghai \
    FOUNDRY_UPLOAD_PATH=/app/upload \
    SERVER_PORT=8080

RUN mkdir -p /app/upload && ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

WORKDIR /app

# 构建后把 target/foundry-app.jar 复制到 build context 即可
ARG JAR_FILE=foundry-app/target/foundry-app.jar
COPY ${JAR_FILE} app.jar

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget -qO- http://127.0.0.1:${SERVER_PORT}/actuator/health || exit 1

# JVM 参数（JDK25 + G1GC + 容器友好）
# 内存：Initial RAM 40% / Max RAM 70%，留余量给线程栈/元空间/直接内存与系统页缓存
# 虚拟线程由 application.yml 的 spring.threads.virtual.enabled 开启（ThreadLocal 上下文兼容）
# ExitOnOutOfMemoryError：容器环境 OOM 直接退出，让编排自动重启，避免僵死
ENTRYPOINT ["sh", "-c", "exec java \
  -XX:+UseG1GC \
  -XX:MaxGCPauseMillis=200 \
  -XX:InitialRAMPercentage=40 \
  -XX:MaxRAMPercentage=70 \
  -XX:+HeapDumpOnOutOfMemoryError \
  -XX:HeapDumpPath=/app/upload/heapdump.hprof \
  -XX:+ExitOnOutOfMemoryError \
  -XX:+DisableExplicitGC \
  -Djava.security.egd=file:/dev/./urandom \
  -Duser.timezone=Asia/Shanghai \
  -jar /app/app.jar"]
