# -------------------------------
#  Optional build inside Docker
# -------------------------------
# FROM openjdk:17-jdk AS build
# WORKDIR /workspace
# COPY .mvn/ .mvn
# COPY mvnw .
# COPY pom.xml .
# COPY src ./src
# RUN ./mvnw -DskipTests package
# -------------------------------

# Run pre-built JAR
# Use Eclipse Temurin 17 with the JDK variant
FROM eclipse-temurin:17-jdk-focal
WORKDIR /app

# Accept the profile dynamically at build time (default = dev)
ARG PROFILE=dev
ENV SPRING_PROFILES_ACTIVE=${PROFILE}

# Copy the pre-built JAR
COPY target/*.jar app.jar

# Copy the correct profile-specific YAML into the container
COPY src/main/resources/application-${PROFILE}.yml ./application.yml

# Expose port (same as your app)
EXPOSE 8080

# Run the Spring Boot app
ENTRYPOINT ["java","-jar","app.jar"]
