FROM gradle:8.5-jdk17 AS builder

WORKDIR /app
COPY . .
RUN gradle :backend:shadowJar --no-daemon

FROM openjdk:17-slim

WORKDIR /app
COPY --from=builder /app/backend/build/libs/backend-all.jar app.jar

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
