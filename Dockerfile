# Stage 1: Build the JAR with Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Run the JAR (low-memory safe)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 7777

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65", "-Dserver.port=${PORT:-7777}", "-jar", "app.jar"]