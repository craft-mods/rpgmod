#!/bin/sh
# rpgmod のリリースビルド（成果物: build/libs/rpgmod-1.0.0.jar）
set -e
cd "$(dirname "$0")"
./gradlew build
echo ""
echo "ビルド完了: build/libs/rpgmod-1.0.0.jar"
