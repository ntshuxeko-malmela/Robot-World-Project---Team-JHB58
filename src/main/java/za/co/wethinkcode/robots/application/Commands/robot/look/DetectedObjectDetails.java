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
 * Handles the detection of objects (robots, obstacles, edges) in the world.
 * <p>
 * Objects are collected based on visibility, direction, and distance. Mountains
 * block vision for objects behind them in a given direction.
 */
public class DetectedObjectDetails {

    private final List<ObjectDetail> objectDetails;

    /**
     * Constructs a DetectedObjectDetails for a robot at a given position in the world.
     *
     * @param currentPos Current robot's position
     * @param world      The world in which the robot exists
     */
    public DetectedObjectDetails(Position currentPos, World world) {
        objectDetails = new CopyOnWriteArrayList<>();

        // Detect all obstacles, edges, and robots
        Map<Direction, List<ObjectDetail>> obstaclesByDir = detectObstacles(currentPos, world.getObstacleList());
        Map<Direction, List<ObjectDetail>> edgesByDir = detectEdges(currentPos, obstaclesByDir);
        Map<Direction, List<ObjectDetail>> robotsByDir = detectRobots(world.getBots(), currentPos, obstaclesByDir);

        // Combine and sort by direction & distance
        Map<Direction, List<ObjectDetail>> allObjectsByDir =
                combineAndSortObjects(obstaclesByDir, edgesByDir, robotsByDir);

        // Process objects; stop adding further objects in a direction after hitting a mountain
        processObjectsByDirection(allObjectsByDir);
    }

    /**
     * Combines all detected objects into a single map by direction and sorts by distance.
     */
    private Map<Direction, List<ObjectDetail>> combineAndSortObjects(
            Map<Direction, List<ObjectDetail>> obstacles,
            Map<Direction, List<ObjectDetail>> edges,
            Map<Direction, List<ObjectDetail>> robots) {

        Map<Direction, List<ObjectDetail>> allObjects = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) {
            List<ObjectDetail> list = new ArrayList<>();
            list.addAll(obstacles.getOrDefault(dir, Collections.emptyList()));
            list.addAll(edges.getOrDefault(dir, Collections.emptyList()));
            list.addAll(robots.getOrDefault(dir, Collections.emptyList()));
            list.sort(Comparator.comparingInt(ObjectDetail::getDistance));
            allObjects.put(dir, list);
        }
        return allObjects;
    }

    /**
     * Adds objects to final list, stopping at mountains in each direction.
     */
    private void processObjectsByDirection(Map<Direction, List<ObjectDetail>> allObjectsByDirection) {
        allObjectsByDirection.forEach((dir, objects) -> {
            for (ObjectDetail obj : objects) {
                objectDetails.add(obj);
                if ("MOUNTAIN".equals(obj.getType())) break;
            }
        });
    }

    /**
     * Returns all detected objects in JSON format for the LookCommand.
     */
    public JsonArray getSeenObjectDetails() {
        JsonArray jsonArray = new JsonArray();
        for (ObjectDetail detail : objectDetails) {
            JsonObject obj = new JsonObject();
            obj.addProperty("type", detail.getType());
            obj.addProperty("direction", detail.getDirection().toString());
            obj.addProperty("distance", detail.getDistance());
            Optional.ofNullable(detail.getName()).ifPresent(name -> obj.addProperty("name", name));
            Optional.ofNullable(detail.getObstacleType()).ifPresent(type -> obj.addProperty("obstacle_type", type.toString()));
            jsonArray.add(obj);
        }
        return jsonArray;
    }

    /**
     * Detects all edges within visibility range.
     */
    private Map<Direction, List<ObjectDetail>> detectEdges(Position currentPos, Map<Direction, List<ObjectDetail>> obstaclesByDirection) {
        Map<Direction, List<ObjectDetail>> edgesByDir = new EnumMap<>(Direction.class);

        int x = currentPos.getX();
        int y = currentPos.getY();

        Map<Direction, Integer> edgePos = Map.of(
                NORTH, 0,
                WEST, 0,
                SOUTH, HEIGHT - 1,
                EAST, WIDTH - 1
        );

        for (Direction dir : Direction.values()) {
            int distance;
            switch (dir) {
                case NORTH -> {
                    distance = y - edgePos.get(NORTH);
                    if (distance <= VISIBILITY && !isDirectionBlockedByMountain(dir, obstaclesByDirection)) {
                        edgesByDir.computeIfAbsent(NORTH, k -> new ArrayList<>())
                                .add(new ObjectDetail("EDGE", distance, NORTH));
                    }
                }
                case SOUTH -> {
                    distance = edgePos.get(SOUTH) - y;
                    if (distance <= VISIBILITY && !isDirectionBlockedByMountain(dir, obstaclesByDirection)) {
                        edgesByDir.computeIfAbsent(SOUTH, k -> new ArrayList<>())
                                .add(new ObjectDetail("EDGE", distance, SOUTH));
                    }
                }
                case WEST -> {
                    distance = x - edgePos.get(WEST);
                    if (distance <= VISIBILITY && !isDirectionBlockedByMountain(dir, obstaclesByDirection)) {
                        edgesByDir.computeIfAbsent(WEST, k -> new ArrayList<>())
                                .add(new ObjectDetail("EDGE", distance, WEST));
                    }
                }
                case EAST -> {
                    distance = edgePos.get(EAST) - x;
                    if (distance <= VISIBILITY && !isDirectionBlockedByMountain(dir, obstaclesByDirection)) {
                        edgesByDir.computeIfAbsent(EAST, k -> new ArrayList<>())
                                .add(new ObjectDetail("EDGE", distance, EAST));
                    }
                }
            }
        }
        return edgesByDir;
    }

    /**
     * Detects obstacles in each cardinal direction within visibility.
     */
    private Map<Direction, List<ObjectDetail>> detectObstacles(Position currentPos, List<Obstacle> obstacles) {
        Map<Direction, List<ObjectDetail>> obstaclesByDir = new EnumMap<>(Direction.class);
        for (Direction dir : Direction.values()) obstaclesByDir.put(dir, new ArrayList<>());

        for (Obstacle obs : obstacles) {
            for (Direction dir : Direction.values()) {
                Position ref = getObstacleReferencePoint(obs, dir);
                int distance = currentPos.distanceFrom(ref, dir);
                if (distance <= VISIBILITY && isObstacleInDirection(currentPos, obs, dir)) {
                    obstaclesByDir.get(dir).add(new ObjectDetail(obs.getType().toString(), distance, dir));
                }
            }
        }

        obstaclesByDir.values().forEach(list -> list.sort(Comparator.comparingInt(ObjectDetail::getDistance)));
        return obstaclesByDir;
    }

    private boolean isObstacleInDirection(Position currentPos, Obstacle obstacle, Direction dir) {
        Position topLeft = obstacle.getTopLeft();
        Position bottomRight = obstacle.getBottomRight();

        return switch (dir) {
            case NORTH -> currentPos.getX() >= topLeft.getX() && currentPos.getX() <= bottomRight.getX() && currentPos.getY() > bottomRight.getY();
            case SOUTH -> currentPos.getX() >= topLeft.getX() && currentPos.getX() <= bottomRight.getX() && currentPos.getY() < topLeft.getY();
            case EAST -> currentPos.getY() >= topLeft.getY() && currentPos.getY() <= bottomRight.getY() && currentPos.getX() < topLeft.getX();
            case WEST -> currentPos.getY() >= topLeft.getY() && currentPos.getY() <= bottomRight.getY() && currentPos.getX() > bottomRight.getX();
        };
    }

    private Position getObstacleReferencePoint(Obstacle obstacle, Direction dir) {
        return switch (dir) {
            case NORTH, WEST -> obstacle.getBottomRight();
            case SOUTH, EAST -> obstacle.getTopLeft();
        };
    }

    /**
     * Detects other robots within visibility, skipping robots behind mountains.
     */
    private Map<Direction, List<ObjectDetail>> detectRobots(List<Robot> robots, Position currentPos,
                                                            Map<Direction, List<ObjectDetail>> obstaclesByDirection) {
        Map<Direction, List<ObjectDetail>> robotsByDir = new EnumMap<>(Direction.class);

        for (Robot robot : robots) {
            if (robot.getPosition() == null || robot.getPosition().equals(currentPos)) continue;

            Position robotPos = robot.getPosition();
            Direction dir = getDirectionToRobot(currentPos, robotPos);
            if (dir != null) {
                int distance = currentPos.distanceFrom(robotPos, dir);
                if (distance <= VISIBILITY && isObjectVisible(dir, distance, obstaclesByDirection)) {
                    robotsByDir.computeIfAbsent(dir, k -> new ArrayList<>())
                            .add(new ObjectDetail("ROBOT", distance, dir));
                }
            }
        }
        return robotsByDir;
    }

    private Direction getDirectionToRobot(Position currentPos, Position robotPos) {
        if (currentPos.getX() == robotPos.getX()) return robotPos.getY() > currentPos.getY() ? SOUTH : NORTH;
        if (currentPos.getY() == robotPos.getY()) return robotPos.getX() > currentPos.getX() ? EAST : WEST;
        return null;
    }

    /**
     * Checks if a direction is blocked by any mountain.
     */
    private boolean isDirectionBlockedByMountain(Direction dir, Map<Direction, List<ObjectDetail>> obstaclesByDir) {
        return obstaclesByDir.getOrDefault(dir, Collections.emptyList()).stream()
                .anyMatch(obj -> "MOUNTAIN".equals(obj.getType()) && obj.getDistance() <= VISIBILITY);
    }

    /**
     * Checks if an object is visible, i.e., not blocked by any mountain in the direction.
     */
    private boolean isObjectVisible(Direction dir, int distance, Map<Direction, List<ObjectDetail>> obstaclesByDir) {
        List<ObjectDetail> obstacles = obstaclesByDir.getOrDefault(dir, Collections.emptyList());
        for (ObjectDetail obs : obstacles) {
            if ("MOUNTAIN".equals(obs.getType()) && obs.getDistance() <= distance) return false;
        }
        return true;
    }
}

/**
 * Represents an object detected in the world (robot, obstacle, edge).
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

    public String getType() { return type; }
    public int getDistance() { return distance; }
    public Direction getDirection() { return direction; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ObstacleType getObstacleType() { return obstacleType; }
    public void setObstacleType(ObstacleType obstacleType) { this.obstacleType = obstacleType; }
}