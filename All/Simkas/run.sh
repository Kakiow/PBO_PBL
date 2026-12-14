#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

if [ ! -d "out" ]; then
    "$SCRIPT_DIR/build.sh"
fi

java -cp "out:lib/*" com.simkas.cli.AppMain "$@"
