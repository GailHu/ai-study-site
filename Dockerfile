# 多阶段构建：编译 + 运行
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app

# 运行时数据目录（SQLite 等）
RUN mkdir -p /app/data
ENV SPRING_PROFILES_ACTIVE=default \
    JAVA_OPTS="-Xms256m -Xmx512m" \
    SERVER_PORT=8080

COPY --from=build /build/target/langchain-learning-1.0.0.jar /app/app.jar

# SQLite 落到可挂载目录
ENV SPRING_DATASOURCE_URL=jdbc:sqlite:/app/data/langchain-learning.db

EXPOSE 8080

# 沙箱使用容器内 JDK
ENV SANDBOX_JDK_HOME=/opt/java/openjdk

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
