#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

mkdir -p "out"
find "src" -name "*.java" > "out/sources.txt"

javac -encoding UTF-8 -cp "lib/*" -d "out" @"out/sources.txt"
rm -f "out/sources.txt"

echo "Build selesai: $SCRIPT_DIR/out"
