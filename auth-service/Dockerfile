FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

COPY .mvn .mvn
COPY mvnw .
COPY pom.xml ./
COPY src ./src
COPY .env ./

RUN chmod +x mvnw && ./mvnw clean package -DskipTests

ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar


EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
