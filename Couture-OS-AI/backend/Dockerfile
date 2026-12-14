FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY . .
RUN ./mvnw -q -DskipTests package

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
RUN useradd -r -u 1001 couture && mkdir -p /app/uploads && chown -R couture /app
COPY --from=build /workspace/target/couture-os-api-1.0.0.jar /app/app.jar
USER couture
EXPOSE 8080
ENV SERVER_PORT=8080 UPLOAD_DIR=/app/uploads
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
