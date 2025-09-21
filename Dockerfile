# Use Amazon Corretto 21
FROM amazoncorretto:21

WORKDIR /app

# Copy your Spring Boot jar
COPY target/*.jar app.jar

# Expose backend port
EXPOSE 8080

# Run the jar
ENTRYPOINT ["java","-jar","app.jar"]
