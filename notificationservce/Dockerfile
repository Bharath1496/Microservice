# -------------------------------
# Stage 1: Optional build inside Docker (skip if you build JAR locally)
# -------------------------------
# FROM openjdk:17-jdk AS build
# WORKDIR /workspace
# COPY .mvn/ .mvn
# COPY mvnw .
# COPY pom.xml .
# COPY src ./src
# RUN ./mvnw -DskipTests package
# -------------------------------

# Stage 2: Run pre-built JAR
FROM ghcr.io/oracle/openjdk:17-jdk
WORKDIR /app

# Accept the profile dynamically at build time (default = dev)
ARG PROFILE=dev
ENV SPRING_PROFILES_ACTIVE=${PROFILE}

# Copy the pre-built JAR
COPY target/notificationservce-1.jar app.jar

# Copy the correct profile-specific YAML into the container
COPY src/main/resources/application-${PROFILE}.yml ./application.yml

# Expose port (same as your app)
EXPOSE 7074

# Run the Spring Boot app
ENTRYPOINT ["java","-jar","app.jar"]
