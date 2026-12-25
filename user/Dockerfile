FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /workspace

COPY common/build.gradle.kts common/settings.gradle.kts ./common/
COPY user/gradlew ./user/
COPY user/gradle ./user/gradle
COPY user/build.gradle.kts user/settings.gradle.kts ./user/

WORKDIR /workspace/user
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon || true

WORKDIR /workspace
COPY common/src ./common/src
COPY user/src ./user/src

WORKDIR /workspace/user
RUN ./gradlew bootJar -x test --no-daemon

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

COPY --from=builder /workspace/user/build/libs/*-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-Xms128m", "-Xmx384m", "-jar", "app.jar"]