# Use OpenJDK 21 slim base image
FROM openjdk:21-jdk-slim

# Create a non-root user/group to run the app securely
RUN groupadd -r robotworld && useradd -r -g robotworld robotworld

# Set working directory inside container
WORKDIR /app

# Copy the JAR built by your pipeline into the container
COPY . .

# Change ownership so the non-root user can access files
RUN chown -R robotworld:robotworld /app

# Switch to non-root user
USER robotworld

# Expose port 5050 (matches your test & run commands)
EXPOSE 5050

# Run the application with specified port argument
ENTRYPOINT ["java", "-jar", "app.jar", "-p", "5050"]