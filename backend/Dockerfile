# ----------------------------------------------------
# Multi-stage Dockerfile for Spring Boot 3 (Java 17)
# ----------------------------------------------------

# Stage 1: Build the Application
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom.xml and source code
COPY pom.xml .
COPY src ./src

# Package jar skipping tests
RUN mvn clean package -DskipTests

# Stage 2: Minimal Production JRE Image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Create a non-root application user for container security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Copy the built jar from the build stage
COPY --from=build /app/target/*.jar app.jar

# Cloud providers inject PORT environment variable (Render, Heroku, Cloud Run)
ENV PORT=8080
EXPOSE 8080

# Shell-form entrypoint to allow environment variable expansion (${PORT})
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]
