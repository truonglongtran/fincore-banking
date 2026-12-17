# Stage 1: Build file JAR bằng Maven
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

# Copy pom.xml trước để tận dụng Docker layer cache khi không đổi dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy mã nguồn và đóng gói (bỏ qua test vì đã chạy ở CI/máy dev)
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime siêu nhẹ chỉ chứa JRE
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]