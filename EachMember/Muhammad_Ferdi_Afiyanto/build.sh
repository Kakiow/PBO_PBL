#!/usr/bin/env bash
# Kompilasi aplikasi ekspor laporan Java ke build/classes.
set -euo pipefail
cd "$(dirname "$0")"

mkdir -p build/classes
find src/main/java -name '*.java' > build/sources.txt

javac -encoding UTF-8 -Xlint:all \
    -cp "lib/*" \
    -d build/classes \
    @build/sources.txt

echo "Build selesai: build/classes"
