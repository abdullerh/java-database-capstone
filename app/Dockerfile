# ---------- Stage 1: build the JAR with Maven ----------
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

# Download dependencies first (cached unless pom.xml changes)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy the source code and build the JAR (tests skipped for a faster build)
COPY src ./src
RUN mvn clean package -DskipTests -B

# ---------- Stage 2: run with a small JRE-only image ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Run as a non-root user for better security
RUN useradd --system --create-home spring
USER spring

# Copy only the built JAR from the build stage
COPY --from=build /app/target/back-end-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
