# 构建阶段：在容器内编译 Spring Boot 项目（无需宿主机 Maven）
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY settings.xml .
RUN mvn -B -s settings.xml dependency:go-offline -DskipTests || true
COPY src ./src
RUN mvn -B -s settings.xml clean package -DskipTests

# 运行时镜像
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/target/house-pro-server.jar app.jar
EXPOSE 8080
# 数据库地址等通过环境变量注入（见 docker-compose.yml）
ENTRYPOINT ["java", "-jar", "app.jar"]
