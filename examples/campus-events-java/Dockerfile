FROM maven:3.9.12-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./
COPY src/ src/
RUN mvn -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/target/campuspulse-java-1.0.0.jar /app/campuspulse.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/campuspulse.jar"]

