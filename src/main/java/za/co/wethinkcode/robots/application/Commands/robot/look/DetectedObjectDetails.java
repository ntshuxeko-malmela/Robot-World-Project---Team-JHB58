package za.co.wethinkcode.robots.application.Commands.robot.look;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import za.co.wethinkcode.robots.domain.model.Direction;
import za.co.wethinkcode.robots.domain.model.Position;
import za.co.wethinkcode.robots.domain.obstacle.Obstacle;
import za.co.wethinkcode.robots.domain.obstacle.ObstacleType;
import za.co.wethinkcode.robots.domain.robot.Robot;
import za.co.wethinkcode.robots.domain.world.World;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

import static za.co.wethinkcode.robots.infrastructure.config.Config.*;
import static za.co.wethinkcode.robots.domain.model.Direction.*;

/**
 * This class handles the detection of objects (edges, obstacles, robots) in the world.
 */
public class DetectedObjectDetails {
    private final List<ObjectDetail> objectDetails;

    /**
     * Constructs a new DetectedObjectDetails object.
     *
     * @param currentPos The current position of the robot
     * @param world The world in which the robot exists
     */
    public DetectedObjectDetails(Position currentPos, World world) {
        objectDetails = new CopyOnWriteArrayList<>();

        Map<Direction, List<ObjectDetail>> obstaclesByDirection = detectObstacles(currentPos, world.getObstacleList());
        Map<Direction, List<ObjectDetail>> edgesByDirection = detectEdges(currentPos, obstaclesByDirection);
        Map<Direction, List<ObjectDetail>> robotsByDirection = detectRobots(world.getBots(), currentPos, obstaclesByDirection);

        Map<Direction, List<ObjectDetail>> allObjectsByDirection = combineAndSortObjects(
                obstaclesByDirection, edgesByDirection, robotsByDirection
        );

        processObjectsByDirection(allObjectsByDirection);
    }

    /**
     * Combines and sorts detected objects by direction and distance.
     */
    private Map<Direction, List<ObjectDetail>> combineAndSortObjects(
            Map<Direction, List<ObjectDetail>> obstacles,
            Map<Direction, List<ObjectDetail>> edges,
            Map<Direction, List<ObjectDetail>> robots) {

        Map<Direction, List<ObjectDetail>> allObjects = new EnumMap<>(Direction.class);
        Arrays.stream(Direction.values()).forEach(dir -> {
            List<ObjectDetail> objectsInDir = new ArrayList<>();
            objectsInDir.addAll(obstacles.getOrDefault(dir, Collections.emptyList()));
            objectsInDir.addAll(edges.getOrDefault(dir, Collections.emptyList()));
            objectsInDir.addAll(robots.getOrDefault(dir, Collections.emptyList()));
            objectsInDir.sort(Comparator.comparingInt(ObjectDetail::getDistance));
            allObjects.put(dir, objectsInDir);
        });
        return allObjects;
    }

    /**
     * Processes objects in each direction, stopping if a mountain is encountered.
     */
    private void processObjectsByDirection(Map<Direction, List<ObjectDetail>> allObjectsByDirection) {
        allObjectsByDirection.forEach((dir, objectsInDir) -> {
            for (ObjectDetail detail : objectsInDir) {
                objectDetails.add(detail);
                if (detail.getType().equals("MOUNTAIN")) {
                    break;
                }
            }
        });
    }

    /**
     * Gets all details of detected objects in JSON format.
     *
     * @return A JsonArray containing details of all detected objects
     */
    public JsonArray getSeenObjectDetails() {
        JsonArray objectsJsonArray = new JsonArray();
        for (ObjectDetail detail : objectDetails) {
            JsonObject foundObjectJson = new JsonObject();
            foundObjectJson.addProperty("direction", detail.getDirection().toString());
            foundObjectJson.addProperty("type", detail.getType());
            foundObjectJson.addProperty("distance", detail.getDistance());
            Optional.ofNullable(detail.getName()).ifPresent(name -> foundObjectJson.addProperty("name", name));
            Optional.ofNullable(detail.getObstacleType()).ifPresent(type -> foundObjectJson.addProperty("obstacle_type", type.toString()));
            objectsJsonArray.add(foundObjectJson);
        }
        return objectsJsonArray;
    }

    /**
     * Finds all edges within the visible distance.
     *
     * @param currentPos Current robot's position
     * @param obstaclesByDirection Map of obstacles by direction to check for blocking mountains
     * @return Map of directions to lists of detected edge details
     */
    private Map<Direction, List<ObjectDetail>> detectEdges(Position currentPos,
                                                           Map<Direction, List<ObjectDetail>> obstaclesByDirection) {
        Map<Direction, List<ObjectDetail>> edgesByDirection = new EnumMap<>(Direction.class);
        int x = currentPos.getX();
        int y = currentPos.getY();

        Map<Direction, Boolean> edgeChecks = Map.of(
                NORTH, y - VISIBILITY < 0,
                WEST, x - VISIBILITY < 0,
                SOUTH, y + VISIBILITY >= HEIGHT,
                EAST, x + VISIBILITY >= WIDTH
        );

        edgeChecks.forEach((direction, isEdgeVisible) -> {
            if (isEdgeVisible && !isDirectionBlockedByMountain(direction, obstaclesByDirection)) {
                Position edgePos = getEdgePosition(currentPos, direction);
                int distance = currentPos.distanceFrom(edgePos, direction);
                if (isBehindMountain(direction, distance, obstaclesByDirection)) {
                    edgesByDirection.computeIfAbsent(direction, k -> new ArrayList<>())
                            .add(new ObjectDetail("EDGE", distance, direction));
                }
            }
        });
        return edgesByDirection;
    }

    /**
     * Gets the position of the edge in a given direction.
     *
     * @param currentPos Current robot's position
     * @param direction Direction to check
     * @return Position of the edge
     */
    private Position getEdgePosition(Position currentPos, Direction direction) {
        int x = currentPos.getX();
        int y = currentPos.getY();
        return switch (direction) {
            case NORTH -> new Position(x, 0);
            case WEST -> new Position(0, y);
            case SOUTH -> new Position(x, HEIGHT - 1);
            case EAST -> new Position(WIDTH - 1, y);
        };
    }

    /**
     * Detects obstacles within visibility range.
     *
     * @param currentPos Current robot's position
     * @param obstacles List of obstacles in the world
     * @return Map of directions to lists of detected obstacle details
     */
    private Map<Direction, List<ObjectDetail>> detectObstacles(Position currentPos, List<Obstacle> obstacles) {
        Map<Direction, List<ObjectDetail>> obstaclesByDirection = new EnumMap<>(Direction.class);
        Arrays.stream(Direction.values()).forEach(dir -> obstaclesByDirection.put(dir, new ArrayList<>()));

        obstacles.forEach(obstacle ->
                Arrays.stream(Direction.values()).forEach(dir -> {
                    Position visibilityPos = currentPos.newPos(dir, VISIBILITY);
                    if (isObstacleInDirection(currentPos, obstacle, dir, visibilityPos)) {
                        Position refPoint = getObstacleReferencePoint(obstacle, dir);
                        int distance = currentPos.distanceFrom(refPoint, dir);
                        if (distance <= VISIBILITY) {
                            obstaclesByDirection.get(dir).add(new ObjectDetail(obstacle.getType().toString(), distance, dir));
                        }
                    }
                })
        );
        obstaclesByDirection.values().forEach(obstaclesInDir -> obstaclesInDir.sort(Comparator.comparingInt(ObjectDetail::getDistance)));
        return obstaclesByDirection;
    }

    /**
     * Determines if an obstacle is potentially visible in a specific direction.
     */
    private boolean isObstacleInDirection(Position currentPos, Obstacle obstacle, Direction dir, Position targetPos) {
        Position topLeft = obstacle.getTopLeft();
        Position bottomRight = obstacle.getBottomRight();

        return switch (dir) {
            case NORTH -> isObstacleNorth(currentPos, topLeft, bottomRight, targetPos);
            case SOUTH -> isObstacleSouth(currentPos, topLeft, bottomRight, targetPos);
            case EAST  -> isObstacleEast(currentPos, topLeft, bottomRight, targetPos);
            case WEST  -> isObstacleWest(currentPos, topLeft, bottomRight, targetPos);
        };
    }

    private boolean isObstacleNorth(Position currentPos, Position topLeft, Position bottomRight, Position targetPos) {
        return currentPos.getY() > bottomRight.getY() && targetPos.getY() <= bottomRight.getY() &&
                isBetween(currentPos.getX(), topLeft.getX(), bottomRight.getX());
    }

    private boolean isObstacleSouth(Position currentPos, Position topLeft, Position bottomRight, Position targetPos) {
        return currentPos.getY() < topLeft.getY() && targetPos.getY() >= topLeft.getY() &&
                isBetween(currentPos.getX(), topLeft.getX(), bottomRight.getX());
    }

    private boolean isObstacleEast(Position currentPos, Position topLeft, Position bottomRight, Position targetPos) {
        return currentPos.getX() < topLeft.getX() && targetPos.getX() >= topLeft.getX() &&
                isBetween(currentPos.getY(), topLeft.getY(), bottomRight.getY());
    }

    private boolean isObstacleWest(Position currentPos, Position topLeft, Position bottomRight, Position targetPos) {
        return currentPos.getX() > bottomRight.getX() && targetPos.getX() <= bottomRight.getX() &&
                isBetween(currentPos.getY(), topLeft.getY(), bottomRight.getY());
    }

    /**
     * Helper method to check if a value is between two bounds (inclusive).
     */
    private boolean isBetween(int value, int min, int max) {
        return value >= min && value <= max;
    }

    /**
     * Gets the reference point of an obstacle based on viewing direction.
     */
    private Position getObstacleReferencePoint(Obstacle obstacle, Direction dir) {
        return switch (dir) {
            case NORTH, WEST -> obstacle.getBottomRight();
            case SOUTH, EAST -> obstacle.getTopLeft();
        };
    }

    /**
     * Detects robots within visibility range, accounting for mountains blocking vision.
     *
     * @param robots List of all robots in the world
     * @param currentPos Current robot's position
     * @param obstaclesByDirection Map of obstacles by direction to check for blocking mountains
     * @return Map of directions to lists of detected robot details
     */
    private Map<Direction, List<ObjectDetail>> detectRobots(List<Robot> robots, Position currentPos,
                                                            Map<Direction, List<ObjectDetail>> obstaclesByDirection) {
        Map<Direction, List<ObjectDetail>> robotsByDirection = new EnumMap<>(Direction.class);

        robots.stream()
                .filter(robot -> !currentPos.equals(robot.getPosition()))
                .forEach(robot -> {
                    Position robotPos = robot.getPosition();
                    Direction direction = getDirectionToRobot(currentPos, robotPos);

                    if (direction != null) {
                        int distance = currentPos.distanceFrom(robotPos, direction);
                        if (distance <= VISIBILITY && isBehindMountain(direction, distance, obstaclesByDirection)) {
                            robotsByDirection.computeIfAbsent(direction, k -> new ArrayList<>())
                                    .add(new ObjectDetail("ROBOT", distance, direction));
                        }
                    }
                });
        return robotsByDirection;
    }

    /**
     * Determines the cardinal direction from currentPos to robotPos.
     *
     * @param currentPos Current position
     * @param robotPos Target robot position
     * @return The direction, or null if not cardinal
     */
    private Direction getDirectionToRobot(Position currentPos, Position robotPos) {
        int dx = robotPos.getX() - currentPos.getX();
        int dy = robotPos.getY() - currentPos.getY();
        if (dx == 0 && dy > 0) return SOUTH;
        if (dx == 0 && dy < 0) return NORTH;
        if (dy == 0 && dx > 0) return EAST;
        if (dy == 0 && dx < 0) return WEST;
        return null; // Not in cardinal direction
    }

    /**
     * Checks if the view in a direction is blocked by a mountain.
     *
     * @param direction The direction to check
     * @param obstaclesByDirection Map of obstacles by direction
     * @return true if blocked by mountain, false otherwise
     */
    private boolean isDirectionBlockedByMountain(Direction direction, Map<Direction, List<ObjectDetail>> obstaclesByDirection) {
        List<ObjectDetail> obstacles = obstaclesByDirection.getOrDefault(direction, Collections.emptyList());
        return obstacles.stream().anyMatch(detail -> "MOUNTAIN".equals(detail.getType()));
    }

    /**
     * Checks if an object at a given distance is behind any mountain in the direction.
     *
     * @param direction The direction
     * @param distance The distance to the object
     * @param obstaclesByDirection Map of obstacles by direction
     * @return true if the object is behind a mountain, false otherwise
     */
    private boolean isBehindMountain(Direction direction, int distance, Map<Direction, List<ObjectDetail>> obstaclesByDirection) {
        List<ObjectDetail> obstacles = obstaclesByDirection.getOrDefault(direction, Collections.emptyList());
        return obstacles.stream()
                .filter(detail -> "MOUNTAIN".equals(detail.getType()))
                .allMatch(detail -> detail.getDistance() > distance);
    }
}

/**
 * Inner class representing details of a detected object.
 */
class ObjectDetail {
    private final String type;
    private final int distance;
    private final Direction direction;
    private String name;
    private ObstacleType obstacleType;

    public ObjectDetail(String type, int distance, Direction direction) {
        this.type = type;
        this.distance = distance;
        this.direction = direction;
    }

    public String getType() {
        return type;
    }

    public int getDistance() {
        return distance;
    }

    public Direction getDirection() {
        return direction;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ObstacleType getObstacleType() {
        return obstacleType;
    }

    public void setObstacleType(ObstacleType obstacleType) {
        this.obstacleType = obstacleType;
    }
}