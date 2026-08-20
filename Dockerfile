FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/employee-app-1.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]