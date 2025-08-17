# Deployment

## Planning Overview

This project follows a structured planning and documentation process to ensure clarity and maintainability. The planning steps included:

1. **Requirements Gathering:**
   - Defined user stories for all major features (robot launch, movement, world management, REST API, etc.).
   - Documented scenarios and acceptance criteria for each user story.

2. **Wiki Structure Design:**
   - Created a clear wiki structure with dedicated pages for Getting Started, Architecture, API Reference, User Stories, Database Schema, Contributing, Deployment, FAQ, and Changelog.
   - Embedded user stories directly in the wiki for easy access.

3. **Architecture Planning:**
   - Adopted a layered architecture (Presentation, Application, Domain, Persistence) for separation of concerns.
   - Outlined main components and their responsibilities in the Architecture.md.

4. **API Design:**
   - Designed REST API endpoints for world and robot management.
   - Documented endpoints, request/response formats, and error handling in API-Reference.md.

5. **Implementation and Documentation:**
   - Implemented features according to user stories and architecture plan.
   - Updated wiki pages as features and requirements evolved.

---

## Local Deployment
- Build and run as described in [Getting Started](Getting-Started.md).

## Docker Deployment
```sh
docker build -t robotworld .
docker run -p 8080:8080 robotworld
```

## Configuration
- Edit `src/main/resources/config.properties` for custom settings.

---

## API Endpoints (Summary)

See [API Reference](API-Reference.md) for full details.

- **GET /world**: Returns the current or a named world as JSON.
- **POST /robot/{name}**: Launches a robot into the world via JSON command.
- Additional endpoints can be added as the project evolves.

---

This deployment and planning process ensures the project is easy to set up, extend, and maintain, with clear documentation for all contributors.
