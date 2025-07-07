@echo off
setlocal EnableDelayedExpansion

if "%1"=="" (
    echo Usage: build.bat [command]
    echo.
    echo Available commands:
    echo   clean              - Clean the project
    echo   build              - Build the project
    echo   test               - Run all tests with reference and custom servers
    echo   release            - Create a release
    echo   tag                - Tag the current version
    echo   bump-patch         - Bump patch version
    echo   bump-minor         - Bump minor version
    echo   bump-major         - Bump major version
    echo   commit-and-push    - Commit changes and push to repository
    echo   all                - Run clean, test, build, release
    echo   publish-patch      - Bump patch, release, tag, commit and push
    echo   publish-minor      - Bump minor, release, tag, commit and push
    echo   publish-major      - Bump major, release, tag, commit and push
    echo.
    exit /b 1
)

set VERSION_FILE=VERSION
if not exist %VERSION_FILE% (
    echo 1.0.0 > %VERSION_FILE%
)
set /p CURRENT_VERSION=<%VERSION_FILE%
REM Remove any trailing spaces from version
set CURRENT_VERSION=%CURRENT_VERSION: =%
set DEV_VERSION=%CURRENT_VERSION%-SNAPSHOT

if "%1"=="clean" goto clean
if "%1"=="build" goto build
if "%1"=="test" goto test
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

:clean
echo Cleaning project...
mvn clean
goto :eof

:build
echo Building project...
mvn clean install -DskipTests
goto :eof

:test
echo Starting reference server...
start /b java -jar ./libs/reference-server-0.1.0.jar
timeout /t 5 /nobreak >nul
echo.
echo ========================================
echo Running acceptance tests...
echo ========================================
echo.
echo [1/7] Running ClientAcceptanceTest...
call mvn -Dtest=acceptance_test.ClientAcceptanceTest test -e
if errorlevel 1 (
    echo ERROR: ClientAcceptanceTest failed!
    echo Check the output above for details.
) else (
    echo SUCCESS: ClientAcceptanceTest passed!
)
echo.
echo [2/7] Running LaunchAcceptanceTest...
call mvn -Dtest=acceptance_test.LaunchAcceptanceTest test -e
if errorlevel 1 (
    echo ERROR: LaunchAcceptanceTest failed!
    echo Check the output above for details.
) else (
    echo SUCCESS: LaunchAcceptanceTest passed!
)
echo.
echo [3/7] Running LookAcceptanceTest...
call mvn -Dtest=acceptance_test.LookAcceptanceTest test -e
if errorlevel 1 (
    echo ERROR: LookAcceptanceTest failed!
    echo Check the output above for details.
) else (
    echo SUCCESS: LookAcceptanceTest passed!
)
echo.
echo [4/7] Running WorldRobotDeathPitAcceptanceTest...
call mvn -Dtest=acceptance_test.WorldTests.WorldRobotDeathPitAcceptanceTest test -e
if errorlevel 1 (
    echo ERROR: WorldRobotDeathPitAcceptanceTest failed!
    echo Check the output above for details.
) else (
    echo SUCCESS: WorldRobotDeathPitAcceptanceTest passed!
)
echo.
echo [5/7] Running WorldInitializationAcceptanceTest...
call mvn -Dtest=acceptance_test.WorldTests.WorldInitializationAcceptanceTest test -e
if errorlevel 1 (
    echo ERROR: WorldInitializationAcceptanceTest failed!
    echo Check the output above for details.
) else (
    echo SUCCESS: WorldInitializationAcceptanceTest passed!
)
echo.
echo [6/7] Running WorldPositionValidationAcceptanceTest...
call mvn -Dtest=acceptance_test.WorldTests.WorldPositionValidationAcceptanceTest test -e
if errorlevel 1 (
    echo ERROR: WorldPositionValidationAcceptanceTest failed!
    echo Check the output above for details.
) else (
    echo SUCCESS: WorldPositionValidationAcceptanceTest passed!
)
echo.
echo [7/7] Running WorldRobotAdditionAcceptanceTest...
call mvn -Dtest=acceptance_test.WorldTests.WorldRobotAdditionAcceptanceTest test -e
if errorlevel 1 (
    echo ERROR: WorldRobotAdditionAcceptanceTest failed!
    echo Check the output above for details.
) else (
    echo SUCCESS: WorldRobotAdditionAcceptanceTest passed!
)
echo.
echo Killing reference server...
taskkill /f /im java.exe 2>nul
timeout /t 5 /nobreak >nul
echo.
echo ========================================
echo Starting My codebase server...
echo ========================================
echo Starting server in background...
start /b mvn exec:java -Dexec.mainClass=za.co.wethinkcode.robots.server.MultiServers -Dtest.mode=true
timeout /t 5 /nobreak >nul
echo.
echo Running all tests...
echo n | call mvn test
if errorlevel 1 (
    echo.
    echo ==========================================
    echo ERROR: Some tests failed
    echo ==========================================
    echo Check the detailed output above for error information.
    echo You can also check the test reports in target/surefire-reports/
) else (
    echo.
    echo ==========================================
    echo SUCCESS: All tests passed!
    echo ==========================================
)
echo.
echo Killing My codebase server...
taskkill /f /im java.exe 2>nul
timeout /t 2 /nobreak >nul
echo Tests completed
goto :eof

:release
echo Creating release build...
echo Current version: %CURRENT_VERSION%
echo Building release package...
call mvn clean package -DskipTests
echo Maven build completed with exit code: %errorlevel%
if errorlevel 1 (
    echo ERROR: Maven build failed
    goto :eof
)
echo Checking for release jar file...
if exist target\robot-world-%CURRENT_VERSION%-jar-with-dependencies.jar (
    echo Found release jar, copying to libs directory...
    copy target\robot-world-%CURRENT_VERSION%-jar-with-dependencies.jar libs\my-server-%CURRENT_VERSION%.jar
    if errorlevel 1 (
        echo ERROR: Failed to copy release jar
    ) else (
        echo Successfully created release jar: libs\my-server-%CURRENT_VERSION%.jar
        echo Adding to git...
        git add libs\my-server-%CURRENT_VERSION%.jar 2>nul
        echo Release build completed successfully!
        exit /b 0
    )
) else (
    echo ERROR: Could not find release jar file: target\robot-world-%CURRENT_VERSION%-jar-with-dependencies.jar
    echo Listing target directory contents:
    dir target\robot-world-*.jar
    exit /b 1
)
exit /b 0

:tag
echo Tagging release...
git tag -a v%CURRENT_VERSION% -m "Release v%CURRENT_VERSION%"
git push origin v%CURRENT_VERSION%
echo Tagged and pushed v%CURRENT_VERSION%
goto :eof

:bump_patch
call :parse_version %CURRENT_VERSION%
set /a NEW_PATCH=%PATCH% + 1
set NEW_VERSION=%MAJOR%.%MINOR%.%NEW_PATCH%
echo Bumping patch: %CURRENT_VERSION% to !NEW_VERSION!
echo !NEW_VERSION! > %VERSION_FILE%
powershell -Command "(Get-Content pom.xml) -replace '<version>%CURRENT_VERSION%-SNAPSHOT</version>', '<version>!NEW_VERSION!-SNAPSHOT</version>' | Set-Content pom.xml"
goto :eof

:bump_minor
call :parse_version %CURRENT_VERSION%
set /a NEW_MINOR=%MINOR% + 1
set NEW_VERSION=%MAJOR%.!NEW_MINOR!.0
echo Bumping minor: %CURRENT_VERSION% to !NEW_VERSION!
echo !NEW_VERSION! > %VERSION_FILE%
powershell -Command "(Get-Content pom.xml) -replace '<version>%CURRENT_VERSION%-SNAPSHOT</version>', '<version>!NEW_VERSION!-SNAPSHOT</version>' | Set-Content pom.xml"
goto :eof

:bump_major
call :parse_version %CURRENT_VERSION%
set /a NEW_MAJOR=%MAJOR% + 1
set NEW_VERSION=!NEW_MAJOR!.0.0
echo Bumping major: %CURRENT_VERSION% to !NEW_VERSION!
echo !NEW_VERSION! > %VERSION_FILE%
powershell -Command "(Get-Content pom.xml) -replace '<version>%CURRENT_VERSION%-SNAPSHOT</version>', '<version>!NEW_VERSION!-SNAPSHOT</version>' | Set-Content pom.xml"
goto :eof

:commit_and_push
echo Committing changes...
git add .
git commit -m "Bump version to %CURRENT_VERSION%"
echo Pushing changes...
git push
echo Changes committed and pushed
goto :eof

:all
echo === Running complete workflow ===
echo.
echo === 1. Cleaning ===
call mvn clean
if errorlevel 1 (
    echo ERROR: Clean failed, but continuing...
) else (
    echo Clean completed successfully!
)
echo.
echo === 2. Running tests ===
echo About to run tests...
call :test
if errorlevel 1 (
    echo WARNING: Tests failed, but continuing...
) else (
    echo Tests completed!
)
echo.
echo === 3. Building ===
echo About to build...
call mvn clean install -DskipTests
if errorlevel 1 (
    echo ERROR: Build failed, but continuing...
) else (
    echo Build completed successfully!
)
echo.
echo === 4. Creating release ===
echo About to create release...
call :release
if errorlevel 1 (
    echo ERROR: Release failed, but continuing...
) else (
    echo Release completed successfully!
)
echo.
echo === Complete workflow finished ===
goto :eof

:publish_patch
echo === Publishing patch release ===
call :bump_patch
call :release
call :tag
call :commit_and_push
echo === Patch release published successfully ===
goto :eof

:publish_minor
echo === Publishing minor release ===
call :bump_minor
call :release
call :tag
call :commit_and_push
echo === Minor release published successfully ===
goto :eof

:publish_major
echo === Publishing major release ===
call :bump_major
call :release
call :tag
call :commit_and_push
echo === Major release published successfully ===
goto :eof

:parse_version
for /f "tokens=1,2,3 delims=." %%a in ("%1") do (
    set MAJOR=%%a
    set MINOR=%%b
    set PATCH=%%c
)
goto :eof
