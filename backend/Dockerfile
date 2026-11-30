# ----------------------------------------------------
# Multi-stage Dockerfile for Spring Boot 3 (Java 17)
# Optimized for cloud memory constraints (512MB RAM)
# ----------------------------------------------------

# Stage 1: Build the Application
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Cap Maven memory usage to prevent Render 512MB OOM kill
ENV MAVEN_OPTS="-Xmx384m -XX:+UseG1GC"

# Copy pom.xml and source code
COPY pom.xml .
COPY src ./src

# Package jar skipping tests
RUN mvn clean package -DskipTests

# Stage 2: Production JRE Image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy the built jar from the build stage
COPY --from=build /app/target/*.jar app.jar

# Cloud providers inject PORT environment variable (Render, Heroku, Cloud Run)
ENV PORT=8080
EXPOSE 8080

# Run with bounded memory to safely run within free tier limits
ENTRYPOINT ["sh", "-c", "java -Xmx350m -XX:+UseSerialGC -Dserver.port=${PORT:-8080} -jar app.jar"]
