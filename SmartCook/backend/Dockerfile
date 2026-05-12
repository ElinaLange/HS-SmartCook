# 1) Build-Stage mit Gradle-Wrapper (Kotlin-DSL)
FROM openjdk:17-jdk-slim AS builder
WORKDIR /app

# Gradle-Wrapper ins Image kopieren
COPY gradlew .
COPY gradle gradle
COPY gradle/libs.versions.toml gradle/libs.versions.toml
RUN chmod +x gradlew

# Nur die Build-Skripte kopieren (hier Kotlin-DSL)
COPY settings.gradle.kts .
COPY build.gradle.kts .

# 1.3) Backend-Modul-Buildskript kopieren
COPY backend/build.gradle.kts backend/build.gradle.kts
COPY common/ common/

# 1.4) Abhängigkeiten für das Backend vorgeladen (Cache)
RUN ./gradlew --no-daemon backend:dependencies

# 1.5) Quellcode des Backend-Moduls kopieren und Jar bauen
COPY common/src common/src
COPY backend/src backend/src
COPY application.properties backend/src/main/resources/

RUN ./gradlew --no-daemon clean backend:bootJar

# 2) Runtime-Stage: nur das fertige Jar
FROM openjdk:17-jdk-slim
WORKDIR /app

# Aus dem Builder-Stage übernehmen
COPY --from=builder /app/backend/build/libs/*.jar app.jar

# Dein Spring-Boot hört auf 8080
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
