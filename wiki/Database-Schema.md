# Database Schema

## World Table
| Column     | Type    | Description                |
|------------|---------|----------------------------|
| id         | INTEGER | Primary key                |
| name       | TEXT    | World name (unique)        |
| width      | INTEGER | World width                |
| height     | INTEGER | World height               |

## Obstacle Table
| Column     | Type    | Description                |
|------------|---------|----------------------------|
| id         | INTEGER | Primary key                |
| world_id   | INTEGER | Foreign key to World       |
| type       | TEXT    | Obstacle type (MOUNTAIN, PIT, etc.) |
| x          | INTEGER | X position                 |
| y          | INTEGER | Y position                 |

## Robot Table
| Column     | Type    | Description                        |
|------------|---------|------------------------------------|
| id         | INTEGER | Primary key                        |
| world_id   | INTEGER | Foreign key to World               |
| name       | TEXT    | Robot name (unique per world)      |
| type       | TEXT    | Robot type (sniper, soldier, etc.) |
| x          | INTEGER | X position                         |
| y          | INTEGER | Y position                         |
| direction  | TEXT    | Direction (NORTH, EAST, etc.)      |
| status     | TEXT    | Status (NORMAL, DEAD, etc.)        |
| shields    | INTEGER | Shields remaining                  |
| shots      | INTEGER | Shots remaining                    |


