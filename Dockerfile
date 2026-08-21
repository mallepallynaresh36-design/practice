# ---------- Stage 1: Build the WAR using Maven ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copy pom first so dependency layer is cached separately from source changes
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Stage 2: Runtime - Tomcat serving the WAR ----------
FROM tomcat:10.1-jdk17-temurin
LABEL maintainer="devops-team"

# Remove default ROOT app and deploy our WAR as ROOT so it's served at "/"
RUN rm -rf /usr/local/tomcat/webapps/ROOT
COPY --from=build /app/target/ecommerce-app.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

# Basic healthcheck so orchestrators (Docker/K8s) know when the app is ready
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s \
  CMD curl -f http://localhost:8080/ || exit 1

CMD ["catalina.sh", "run"]
