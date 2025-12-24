FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app

# Gradle wrapper and settings
COPY gradlew gradlew
COPY gradle gradle
COPY settings.gradle.kts build.gradle.kts ./

# Module build scripts and sources
COPY order-service order-service
COPY payment-service payment-service

RUN chmod +x gradlew
RUN ./gradlew :payment-service:bootJar -x test --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=builder /app/payment-service/build/libs/payment-service-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

