@echo off
setlocal EnableDelayedExpansion

REM File Paths and Version Management
set VERSION_FILE=VERSION
if not exist %VERSION_FILE% (
    echo 1.0.0 > %VERSION_FILE%
)
set /p CURRENT_VERSION=<%VERSION_FILE%
REM Remove any trailing spaces from version
set CURRENT_VERSION=%CURRENT_VERSION: =%
set DEV_VERSION=%CURRENT_VERSION%-SNAPSHOT

REM Command Line Interface
if "%1"=="" (
    echo Usage: build.bat [command]
    echo.
    echo Available commands:
    echo   clean              - Clean the project
    echo   build              - Build the project
    echo   test               - Run all tests ^(iteration1, iteration2, unittest^)
    echo   test-iteration1    - Run iteration 1 tests with 1x1 world
    echo   test-iteration2    - Run iteration 2 tests with 2x2 world
    echo   test-unittest      - Run unit tests with custom server
    echo   release            - Create a release
    echo   tag                - Tag the current version
    echo   bump-patch         - Bump patch version
    echo   bump-minor         - Bump minor version
    echo   bump-major         - Bump major version
    echo   commit-and-push    - Commit changes and push to repository
    echo   all                - Run clean, test-iteration1, test-iteration2, test-unittest, build, release
    echo   publish-patch      - Bump patch, release, tag, commit and push
    echo   publish-minor      - Bump minor, release, tag, commit and push
    echo   publish-major      - Bump major, release, tag, commit and push
    echo.
    exit /b 1
)

REM Command Routing
if "%1"=="clean" goto clean
if "%1"=="build" goto build
if "%1"=="test" goto test
if "%1"=="test-iteration1" goto test_iteration1
if "%1"=="test-iteration2" goto test_iteration2
if "%1"=="test-unittest" goto test_unittest
if "%1"=="release" goto release
if "%1"=="tag" goto tag
if "%1"=="bump-patch" goto bump_patch
if "%1"=="bump-minor" goto bump_minor
if "%1"=="bump-major" goto bump_major
if "%1"=="commit-and-push" goto commit_and_push
if "%1"=="all" goto all
if "%1"=="publish-patch" goto publish_patch
if "%1"=="publish-minor" goto publish_minor
if "%1"=="publish-major" goto publish_major

echo Unknown command: %1
echo Run "build.bat" without arguments to see available commands.
exit /b 1

REM ========================================
REM BASIC COMMANDS
REM ========================================

:clean
echo Cleaning project...
mvn clean
goto :eof

:build
echo Building project...
mvn clean install -DskipTests
goto :eof

REM ========================================
REM TEST COMMANDS
REM ========================================

:test
echo Running all tests ^(iteration1, iteration2, unittest^)...
call :test_iteration1
call :test_iteration2
call :test_unittest
goto :eof

:test_iteration1
echo Starting reference server with 1x1 world...
start /b java -jar ./libs/reference-server-0.2.3.jar -p 5000 -s 1
timeout /t 5 /nobreak >nul
echo Running iteration 1 acceptance tests...
call mvn -Dtest=acceptance_test.ClientAcceptanceTest test
call mvn -Dtest=acceptance_test.LaunchAcceptanceTest test
call mvn -Dtest=acceptance_test.LookAcceptanceTest test
call mvn -Dtest=acceptance_test.WorldTests.WorldRobotDeathPitAcceptanceTest test
call mvn -Dtest=acceptance_test.WorldTests.WorldInitializationAcceptanceTest test
call mvn -Dtest=acceptance_test.WorldTests.WorldPositionValidationAcceptanceTest test
call mvn -Dtest=acceptance_test.WorldTests.WorldRobotAdditionAcceptanceTest test
echo Killing reference server...
taskkill /f /im java.exe 2>nul
timeout /t 2 /nobreak >nul
goto :eof

:test_iteration2
echo Starting reference server with 2x2 world...
start /b java -jar ./libs/reference-server-0.2.3.jar -p 5000 -s 2
timeout /t 5 /nobreak >nul
echo Running iteration 2 acceptance tests...
call mvn -Dtest=acceptance_test.Iteration2.LaunchAcceptanceTest test
call mvn -Dtest=acceptance_test.Moveforward.MoveForwardAcceptanceTest test
call mvn -Dtest=acceptance_test.Moveforward.MoveForwardEdgeAcceptanceTest test
echo Killing reference server...
taskkill /f /im java.exe 2>nul
timeout /t 2 /nobreak >nul
goto :eof

:test_unittest
timeout /t 5 /nobreak >nul
echo Starting My codebase server...
start /b mvn exec:java -Dexec.mainClass=za.co.wethinkcode.robots.server.MultiServers -Dexec.args="-p 5000 -s 2" -Dtest.mode=true
timeout /t 5 /nobreak >nul
echo Running all tests...
echo n | call mvn test
echo Killing My codebase server...
taskkill /f /im java.exe 2>nul
timeout /t 2 /nobreak >nul
goto :eof

REM ========================================
REM RELEASE COMMANDS
REM ========================================

:release
echo Switch to release version...
powershell -Command "(Get-Content pom.xml) -replace '<version>%DEV_VERSION%</version>', '<version>%CURRENT_VERSION%</version>' | Set-Content pom.xml"
call mvn clean package -DskipTests
echo Switch back to development version...
powershell -Command "(Get-Content pom.xml) -replace '<version>%CURRENT_VERSION%</version>', '<version>%DEV_VERSION%</version>' | Set-Content pom.xml"
copy target\robot-world-%CURRENT_VERSION%-jar-with-dependencies.jar libs\my-server-%CURRENT_VERSION%.jar
git add libs\my-server-%CURRENT_VERSION%.jar
goto :eof

:tag
echo Tagging release...
git tag -a v%CURRENT_VERSION% -m "Release v%CURRENT_VERSION%"
git push origin v%CURRENT_VERSION%
goto :eof

REM ========================================
REM VERSION MANAGEMENT
REM ========================================

:bump_patch
call :parse_version %CURRENT_VERSION%
set /a NEW_PATCH=%PATCH% + 1
set NEW_VERSION=%MAJOR%.%MINOR%.%NEW_PATCH%
echo Bumping patch: %CURRENT_VERSION% → %NEW_VERSION%
echo %NEW_VERSION% > %VERSION_FILE%
powershell -Command "(Get-Content pom.xml) -replace '<version>%CURRENT_VERSION%-SNAPSHOT</version>', '<version>%NEW_VERSION%-SNAPSHOT</version>' | Set-Content pom.xml"
goto :eof

:bump_minor
call :parse_version %CURRENT_VERSION%
set /a NEW_MINOR=%MINOR% + 1
set NEW_VERSION=%MAJOR%.%NEW_MINOR%.0
echo Bumping minor: %CURRENT_VERSION% → %NEW_VERSION%
echo %NEW_VERSION% > %VERSION_FILE%
powershell -Command "(Get-Content pom.xml) -replace '<version>%CURRENT_VERSION%-SNAPSHOT</version>', '<version>%NEW_VERSION%-SNAPSHOT</version>' | Set-Content pom.xml"
goto :eof

:bump_major
call :parse_version %CURRENT_VERSION%
set /a NEW_MAJOR=%MAJOR% + 1
set NEW_VERSION=%NEW_MAJOR%.0.0
echo Bumping major: %CURRENT_VERSION% → %NEW_VERSION%
echo %NEW_VERSION% > %VERSION_FILE%
powershell -Command "(Get-Content pom.xml) -replace '<version>%CURRENT_VERSION%-SNAPSHOT</version>', '<version>%NEW_VERSION%-SNAPSHOT</version>' | Set-Content pom.xml"
goto :eof

:commit_and_push
echo Committing changes...
git add .
git commit -m "Bump version to %CURRENT_VERSION%"
echo Pushing changes...
git push
goto :eof

REM ========================================
REM WORKFLOW COMMANDS
REM ========================================

:all
call :clean
call :test_iteration1
call :test_iteration2
call :test_unittest
call :build
call :release
goto :eof

:publish_patch
call :bump_patch
call :release
call :tag
call :commit_and_push
goto :eof

:publish_minor
call :bump_minor
call :release
call :tag
call :commit_and_push
goto :eof

:publish_major
call :bump_major
call :release
call :tag
call :commit_and_push
goto :eof

REM ========================================
REM UTILITY FUNCTIONS
REM ========================================

:parse_version
for /f "tokens=1,2,3 delims=." %%a in ("%1") do (
    set MAJOR=%%a
    set MINOR=%%b
    set PATCH=%%c
)
goto :eof

