# Getting Started

## Prerequisites
- Java 11+ (or your project’s required version)
- Maven or Gradle
- (Optional) Docker

## Setup

1. **Clone the repository:**
   ```sh
   git clone <your-repo-url>
   cd <project-folder>
   ```

2. **Build the project:**
   ```sh
   mvn clean install
   ```

3. **Run the application:**
   ```sh
   java -jar target/robot-world-2.0.0-SNAPSHOT.jar
   ```

4. **Run tests:**
   ```sh
   mvn test
   ```

5. **(Optional) Run with Docker:**
   ```sh
   docker build -t robotworld .
   docker run -p 8080:8080 robotworld
   ```

## Configuration

- Edit `src/main/resources/config.properties` for custom settings.

