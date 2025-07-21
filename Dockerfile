# Use OpenJDK 23 base image
FROM openjdk:21-jre-slim

# Set working directory
WORKDIR /app

# Build using Makefile
RUN groupadd -r robotworld && useradd -r -g robotworld robotworld

# Copy the built JAR (based on Makefile release output)
COPY target/robot-world-*-jar-with-dependencies.jar app.jar

# Change ownership
RUN chown -R robotworld:robotworld /app

# Switch to non-root user
USER robotworld

# Expose the port (5000 based on test commands)
EXPOSE 5050

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar", "-p", "5050"]