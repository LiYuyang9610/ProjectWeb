FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /workspace

ENV GRADLE_OPTS="-Xmx512m -Dorg.gradle.daemon=false -Dorg.gradle.workers.max=1"


COPY common/build.gradle.kts common/settings.gradle.kts ./common/
COPY sharing/gradlew ./sharing/
COPY sharing/gradle ./sharing/gradle
COPY sharing/build.gradle.kts sharing/settings.gradle.kts ./sharing/

WORKDIR /workspace/sharing
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon --max-workers=1 || true

WORKDIR /workspace
COPY common/src ./common/src
COPY sharing/src ./sharing/src

WORKDIR /workspace/sharing
RUN ./gradlew bootJar -x test --no-daemon --max-workers=1 -Dkotlin.daemon.jvm.options=-Xmx512m

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

COPY --from=builder /workspace/sharing/build/libs/*-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-Xms128m", "-Xmx384m", "-jar", "app.jar"]