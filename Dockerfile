# Build Spring Boot jar
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

# Run Spring Boot jar
FROM eclipse-temurin:21-jre
WORKDIR /opt/app
COPY --from=build /app/target/device-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/opt/app/app.jar"]
