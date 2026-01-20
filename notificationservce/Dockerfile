# Stage 1: Build the JAR
FROM eclipse-temurin:17-jdk AS build
WORKDIR /workspace
COPY .mvn/ .mvn
COPY mvnw .
COPY pom.xml .
COPY src ./src
RUN ./mvnw -DskipTests package

# Stage 2: Run the JAR
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/target/notificationservce-1.jar app.jar
EXPOSE 7074
ENTRYPOINT ["java","-jar","app.jar"]
