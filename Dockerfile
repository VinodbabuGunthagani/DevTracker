# ==========================
# Stage 1: Build the project
# ==========================
FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /app

# Copy Maven configuration
COPY pom.xml .

# Download dependencies
RUN mvn dependency:go-offline

# Copy source
COPY src ./src

# Download Playwright browsers during build
RUN mvn exec:java \
    -Dexec.mainClass=com.microsoft.playwright.CLI \
    -Dexec.args="install"

# Build WAR
RUN mvn clean package -DskipTests


# ==========================
# Stage 2: Runtime
# ==========================
FROM tomcat:9-jdk21

# Install Linux libraries required by Chromium
RUN apt-get update && apt-get install -y \
    libglib2.0-0 \
    libnspr4 \
    libnss3 \
    libdbus-1-3 \
    libatk1.0-0t64 \
    libatk-bridge2.0-0t64 \
    libatspi2.0-0t64 \
    libx11-6 \
    libxcomposite1 \
    libxdamage1 \
    libxext6 \
    libxfixes3 \
    libxrandr2 \
    libgbm1 \
    libxcb1 \
    libxkbcommon0 \
    libasound2t64 \
    fonts-liberation \
    ca-certificates \
    wget \
    && rm -rf /var/lib/apt/lists/*

# Tell Playwright where browsers are located
ENV PLAYWRIGHT_BROWSERS_PATH=/ms-playwright

# Copy downloaded browsers from build stage
COPY --from=build /root/.cache/ms-playwright /ms-playwright

# Deploy application
RUN rm -rf /usr/local/tomcat/webapps/*

COPY --from=build /app/target/DevTracker-1.0.0.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

CMD ["catalina.sh", "run"]