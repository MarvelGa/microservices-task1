# Stage 1: Build
FROM gradle:jdk17-alpine AS build

WORKDIR /app

COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle settings.gradle ./
COPY resource-service/build.gradle ./resource-service/
COPY song-service/build.gradle ./song-service/
COPY eureka-server/build.gradle ./eureka-server/

RUN chmod +x gradlew

RUN ./gradlew :eureka-server:dependencies --no-daemon

COPY eureka-server/src ./eureka-server/src

RUN ./gradlew :eureka-server:bootJar --no-daemon -x test

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine AS runtime

WORKDIR /app

COPY --from=build /app/eureka-server/build/libs/*.jar app.jar

EXPOSE 8761

CMD ["java", "-jar", "app.jar"]
