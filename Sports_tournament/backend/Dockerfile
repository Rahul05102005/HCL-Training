# Build stage: installs core-java domain module and packages the Spring Boot backend
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /workspace

COPY core-java/pom.xml core-java/pom.xml
COPY core-java/src core-java/src
RUN mvn -B -f core-java/pom.xml clean install -DskipTests

COPY backend/pom.xml backend/pom.xml
COPY backend/src backend/src
RUN mvn -B -f backend/pom.xml package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S sportx && adduser -S sportx -G sportx
COPY --from=builder /workspace/backend/target/*.jar app.jar
RUN chown sportx:sportx app.jar
USER sportx

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=40s --retries=3 \
  CMD wget -qO- http://127.0.0.1:8080/actuator/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
