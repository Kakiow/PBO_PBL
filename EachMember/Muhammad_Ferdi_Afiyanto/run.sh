#!/usr/bin/env bash
# Menjalankan aplikasi. Tanpa argumen membuka GUI; lihat --help untuk CLI.
set -euo pipefail
cd "$(dirname "$0")"

if [ ! -d build/classes ]; then
    ./build.sh
fi

exec java -cp "build/classes:lib/*" com.simkas.laporan.App "$@"
