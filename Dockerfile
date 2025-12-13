FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Копируем готовый JAR файл
COPY target/harmony-backend-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]