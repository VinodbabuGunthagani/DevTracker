# DevTracker

DevTracker is an AI-powered learning platform built on Java and deployed as a servlet-based web application. It combines user authentication, dynamic content rendering, and automated PDF generation to help users track and document their learning progress.

🔗 **Live demo:** [devtracker-in6f.onrender.com](https://devtracker-in6f.onrender.com/)

> Hosted on Render's free tier — the app may take a few seconds to spin up on first load if it's been idle.

## Features

- **AI-powered learning tracking** — core platform for logging and monitoring learning progress
- **Authentication** — supports both local sign-in (password hashing via BCrypt) and Google OAuth login
- **Dynamic web UI** — server-rendered pages using JSP/JSTL on a Servlet backend
- **PDF export** — generates reports/certificates using OpenHTMLToPDF and Playwright (headless Chromium)
- **HTML parsing/scraping** — content processing via Jsoup
- **Persistent storage** — MySQL database accessed through a HikariCP connection pool
- **Containerized deployment** — multi-stage Docker build that packages the app as a WAR and serves it from Tomcat

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Build tool | Maven |
| Web layer | Java Servlets, JSP, JSTL |
| Database | MySQL (via HikariCP) |
| Auth | Google OAuth Client, BCrypt (jBCrypt) |
| PDF generation | OpenHTMLToPDF, Microsoft Playwright |
| HTML parsing | Jsoup |
| JSON | Gson |
| Packaging/Runtime | WAR deployed on Apache Tomcat 9 |
| Containerization | Docker (multi-stage build) |

## Prerequisites

- JDK 21
- Maven 3.9+
- MySQL database
- (For Docker) Docker installed locally

## Getting Started

### Run locally with Maven

```bash
# Clone the repository
git clone https://github.com/VinodbabuGunthagani/DevTracker.git
cd DevTracker

# Install dependencies
mvn dependency:go-offline

# Build the WAR file
mvn clean package

# Deploy the generated target/DevTracker-1.0.0.war to a servlet container (e.g. Tomcat 9)
```

### Run with Docker

The project ships with a multi-stage `Dockerfile` that builds the WAR, installs Playwright/Chromium, and serves the app via Tomcat.

```bash
# Build the image
docker build -t devtracker .

# Run the container
docker run -p 8080:8080 devtracker
```

The app will be available at `http://localhost:8080`.

### Configuration

Configure your MySQL connection and Google OAuth credentials as appropriate for your environment before running the app (e.g. via environment variables or a config file, depending on your deployment setup).

## Project Structure

```
DevTracker/
├── src/main/         # Application source (Java, JSP, resources)
├── pom.xml           # Maven build configuration
├── Dockerfile         # Multi-stage build: Maven build → Tomcat runtime
└── .gitignore
```

## License

No license specified yet — consider adding one (e.g. MIT, Apache 2.0) to clarify usage terms for others.
