# syntax=docker/dockerfile:1
#
# Многостадийная сборка:
#   base    — JDK 21 и обёртка Gradle
#   test    — прогон JUnit-тестов при сборке: красные тесты = нет образа
#   runtime — только JRE и готовый jar; запускает контрольный пример и завершается

FROM eclipse-temurin:21-jdk AS base
WORKDIR /app
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x gradlew

# ---------------------------------------------------------------- тесты
FROM base AS test
COPY src ./src
RUN ./gradlew test jar --no-daemon --console=plain

# -------------------------------------------------------------- рантайм
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
# Явная зависимость от стадии test: чтобы собрать runtime, BuildKit обязан
# сначала успешно выполнить test. Упавший тест — образа нет.
COPY --from=test /app/build/libs/app.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
