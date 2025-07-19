# Use OpenJDK 23 base image
FROM openjdk:23-jdk-slim

# Install Maven and Make
RUN apt-get update && apt-get install -y maven make

# Set working directory
WORKDIR /app

# Copy project files
COPY . .

# Build using Makefile
RUN make build && ls -l target/

# Copy the built JAR (based on Makefile release output)
COPY target/robot-world-*.jar app.jar

# Expose the port (5000 based on test commands)
EXPOSE 5000

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar", "-p", "5000", "-s", "2"]