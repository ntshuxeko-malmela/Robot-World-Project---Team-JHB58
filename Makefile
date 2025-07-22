
.PHONY: clean build test test-iteration1 test-iteration2 test-unittest release tag all bump-patch bump-minor bump-major commit-and-push docker-build docker-run docker-test docker-publish docker-clean

# File Paths
version_file = VERSION
current_version = $(shell cat $(version_file))
dev_version = $(current_version)-SNAPSHOT

define bump_version
$(eval MAJOR = $(shell echo $(current_version) | cut -d '.' -f 1))
$(eval MINOR = $(shell echo $(current_version) | cut -d '.' -f 2))
$(eval PATCH = $(shell echo $(current_version) | cut -d '.' -f 3))
endef

# Clean
clean:
	@echo "Cleaning project..."
	@mvn clean

# Build
build:
	@echo "Building project..."
	@mvn clean install -DskipTests

# Test
test:
	@echo "Running all tests (iteration1, iteration2, unittest)..."
	@$(MAKE) test-iteration1
	@$(MAKE) test-iteration2
	@$(MAKE) test-unittest

test-iteration1:
	@echo "Starting reference server with 1x1 world..."
	@java -jar ./libs/reference-server-0.2.3.jar -p 5000 -s 1 > /dev/null 2>&1 & \
		echo $$! > ref_server.pid
	@sleep 5
	@echo "Running acceptance tests..."
	@mvn -Dtest=acceptance_test.ClientAcceptanceTest test
	@mvn -Dtest=acceptance_test.LaunchAcceptanceTest test
	@mvn -Dtest=acceptance_test.LookAcceptanceTest test
	@mvn -Dtest=acceptance_test.WorldTests.WorldRobotDeathPitAcceptanceTest test
	@mvn -Dtest=acceptance_test.WorldTests.WorldInitializationAcceptanceTest test
	@mvn -Dtest=acceptance_test.WorldTests.WorldPositionValidationAcceptanceTest test
	@mvn -Dtest=acceptance_test.WorldTests.WorldRobotAdditionAcceptanceTest test
	@echo "Killing reference server..."
	@kill -9 `cat ref_server.pid` || true
	@rm -f ref_server.pid

test-iteration2:
	@echo "Starting reference server with 2x2 world..."
	@java -jar ./libs/reference-server-0.2.3.jar -p 5000 -s 2 > /dev/null 2>&1 & \
		echo $$! > ref_server.pid
	@sleep 5
	@mvn -Dtest=acceptance_test.Iteration2.LaunchAcceptanceTest test
	@mvn -Dtest=acceptance_test.LookAcceptanceTest test
	@mvn -Dtest=acceptance_test.Moveforward.MoveForwardAcceptanceTest test
	@mvn -Dtest=acceptance_test.Moveforward.MoveForwardEdgeAcceptanceTest test
	@echo "Killing reference server..."
	@kill -9 `cat ref_server.pid` || true
	@rm -f ref_server.pid

test-unittest:
	@sleep 5
	@echo "Starting My codebase server..."
	@mvn exec:java -Dexec.mainClass="za.co.wethinkcode.robots.server.MultiServers" -Dexec.args="-p 5000  -s2" > /dev/null 2>&1 & \
		echo $$! > my_server.pid
	@sleep 5
	@echo "Running all tests..."
	@mvn test
	@echo "Killing My codebase server..."
	@kill -9 `cat my_server.pid` || true
	@rm -f my_server.pid

# Release
release:
	@echo "Switch to release version..."
	@sed -i "s/<version>$(dev_version)<\/version>/<version>$(current_version)<\/version>/" pom.xml
	@mvn clean package -DskipTests
	@echo "Switch back to new version..."
	@sed -i "s/<version>$(current_version)<\/version>/<version>$(dev_version)<\/version>/" pom.xml
	@cp target/robot-world-$(current_version)-jar-with-dependencies.jar libs/my-server-$(current_version).jar
	@git add libs/my-server-$(current_version).jar

# Tag
tag:
	@echo "Tagging release..."
	@git tag -a v$(current_version) -m "Release v$(current_version)"
	@git push origin v$(current_version)

# Bump Patch
bump-patch:
	@$(call bump_version)
	@bash -c '\
		MAJOR=$(MAJOR); \
		MINOR=$(MINOR); \
		PATCH=$(PATCH); \
		NEW_VERSION=$$MAJOR.$$MINOR.$$((PATCH + 1)); \
		echo "Bumping patch: $(current_version) → $$NEW_VERSION"; \
		echo $$NEW_VERSION > $(version_file); \
		sed -i "s/<version>$(current_version)-SNAPSHOT<\/version>/<version>$$NEW_VERSION-SNAPSHOT<\/version>/" pom.xml \
	'

# Bump Minor
bump-minor:
	@$(call bump_version)
	@bash -c '\
		MAJOR=$(MAJOR); \
		MINOR=$(MINOR); \
		NEW_VERSION=$$MAJOR.$$((MINOR + 1)).0; \
		echo "Bumping minor: $(current_version) → $$NEW_VERSION"; \
		echo $$NEW_VERSION > $(version_file); \
		sed -i "s/<version>$(current_version)-SNAPSHOT<\/version>/<version>$$NEW_VERSION-SNAPSHOT<\/version>/" pom.xml \
	'

# Bump Major
bump-major:
	@$(call bump_version)
	@bash -c '\
		MAJOR=$(MAJOR); \
		NEW_VERSION=$$((MAJOR + 1)).0.0; \
		echo "Bumping major: $(current_version) → $$NEW_VERSION"; \
		echo $$NEW_VERSION > $(version_file); \
		sed -i "s/<version>$(current_version)-SNAPSHOT<\/version>/<version>$$NEW_VERSION-SNAPSHOT<\/version>/" pom.xml \
	'

# Commit and Push
commit-and-push:
	@echo "Committing changes..."
	@git add .
	@git commit -m "Bump version to $(current_version)"
	@echo "Pushing changes..."
	@git push

all: clean test-iteration1 test-iteration2 test-unittest build release

publish-patch: bump-patch release tag commit-and-push
publish-minor: bump-minor release tag commit-and-push
publish-major: bump-major release tag commit-and-push

# Docker targets
docker-build: build
	@echo "Building Docker image..."
	@docker build -t robot-worlds-server:$(current_version) .
	@docker tag robot-worlds-server:$(current_version) robot-worlds-server:latest
	@echo "Docker image built: robot-worlds-server:$(current_version)"

docker-run:
	@echo "Running Docker container on port 5050..."
	@docker run -d --name robot-worlds-server -p 5050:5050 robot-worlds-server:latest
	@echo "Container started. Server available at http://localhost:5050"
	@echo "To stop: make docker-stop"

docker-stop:
	@echo "Stopping Docker container..."
	@docker stop robot-worlds-server || true
	@docker rm robot-worlds-server || true

docker-test: docker-build
	@echo "Testing Docker container..."
	@docker run -d --name robot-worlds-test -p 5051:5050 robot-worlds-server:$(current_version)
	@sleep 5
	@echo "Running acceptance tests against Docker container on port 5051..."
	@mvn -Dtest=acceptance_test.LaunchAcceptanceTest -Dserver.port=5051 test || true
	@mvn -Dtest=acceptance_test.LookAcceptanceTest -Dserver.port=5051 test || true
	@echo "Stopping test container..."
	@docker stop robot-worlds-test || true
	@docker rm robot-worlds-test || true

docker-publish: docker-build
	@echo "Publishing Docker image to GitLab Container Registry..."
	@docker tag robot-worlds-server:$(current_version) registry.gitlab.wethinkco.de/jaarnoljhb024/brownfields_robot_worlds_3:$(current_version)
	@docker tag robot-worlds-server:$(current_version) registry.gitlab.wethinkco.de/jaarnoljhb024/brownfields_robot_worlds_3:latest
	@docker push registry.gitlab.wethinkco.de/jaarnoljhb024/brownfields_robot_worlds_3:$(current_version)
	@docker push registry.gitlab.wethinkco.de/jaarnoljhb024/brownfields_robot_worlds_3:latest
	@echo "Docker image published to GitLab Container Registry"

docker-clean:
	@echo "Cleaning up Docker images and containers..."
	@docker stop robot-worlds-server robot-worlds-test 2>/dev/null || true
	@docker rm robot-worlds-server robot-worlds-test 2>/dev/null || true
	@docker rmi robot-worlds-server:$(current_version) robot-worlds-server:latest 2>/dev/null || true
	@echo "Docker cleanup completed"