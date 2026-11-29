@echo off
rem rpgmod のリリースビルド（成果物: build\libs\rpgmod-1.0.0.jar）
cd /d %~dp0
call gradlew.bat build
echo.
echo ビルド完了: build\libs\rpgmod-1.0.0.jar
pause
