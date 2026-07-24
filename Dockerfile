# ==========================
# Stage 1: Build the project
# ==========================
FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration
COPY pom.xml .

# Download dependencies (improves build caching)
RUN mvn dependency:go-offline

# Copy source code
COPY src ./src

# Build the WAR
RUN mvn clean package -DskipTests

# ==========================
# Stage 2: Run on Tomcat
# ==========================
FROM tomcat:9-jdk21

RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=build /app/target/DevTracker-1.0.0.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080

CMD ["catalina.sh", "run"]