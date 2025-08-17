# Architecture

## Overview

RobotWorld is designed with a layered architecture to promote separation of concerns, maintainability, and scalability.

## Layered Architecture

1. **Presentation Layer**
   - Handles user interaction via CLI, GUI, or REST API.
   - Receives input, displays output, and communicates with the application layer.

2. **Application Layer**
   - Contains business logic and coordinates actions between the presentation and domain layers.
   - Processes commands, manages game flow, and enforces rules.

3. **Domain Layer**
   - Encapsulates core domain models (World, Robot, Obstacles, etc.) and their behaviors.
   - Contains logic for robot movement, combat, and world state.

4. **Persistence Layer**
   - Responsible for saving and loading world configurations, obstacles, and other persistent data.
   - Interacts with the database (e.g., SQLite) and provides data access to the domain layer.

## Main Components
- **World Engine:** Manages world state, obstacles, and robots.
- **Robot Logic:** Handles robot actions, movement, and combat.
- **REST API:** Exposes endpoints for world and robot management.
- **Persistence Layer:** Saves and restores world configurations.
- **GUI:** (Optional) Visualizes the world and robots.

## Technologies
- Java 11+
- Spring Boot (for REST API)
- SQLite (for persistence)
- Maven (build tool)

---

This layered approach ensures that each part of the system has a clear responsibility, making the codebase easier to test, extend, and maintain.
