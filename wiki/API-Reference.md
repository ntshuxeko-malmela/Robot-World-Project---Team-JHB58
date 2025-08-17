# API Reference

## GET /world
- **Description:** Returns the current world or a named world.
- **Parameters:**
  - `{world}` (optional): Name of the world to restore.
- **Responses:**
  - 200 OK: JSON with world size, obstacles, etc.
  - 404 Not Found: If named world does not exist.

### Example
```http
GET /world
GET /world/myWorld
```
```json
{
  "size": [2, 2],
  "obstacles": [
    { "type": "MOUNTAIN", "position": [1, 1] }
  ]
}
```

---

## POST /robot/{name}
- **Description:** Launches a robot into the world.
- **Body:** JSON Launch command.
- **Responses:**
  - 200 OK: RobotWorld JSON response.
  - 400 Bad Request: Invalid command or duplicate name.
  - 409 Conflict: World is full.

### Example
```http
POST /robot/R2D2
Content-Type: application/json

{
  "robot": "R2D2",
  "command": "launch",
  "arguments": ["sniper", "R2D2"]
}
```

