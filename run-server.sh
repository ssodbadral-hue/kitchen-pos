#!/bin/bash
DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$DIR"
mkdir -p pos-server/out/production/pos-server
find pos-server/src -name "*.java" > /tmp/pos_server_sources.txt
javac -cp "lib/*" -d pos-server/out/production/pos-server @/tmp/pos_server_sources.txt
if [ $? -ne 0 ]; then echo "Compilation failed"; exit 1; fi
java -cp "pos-server/out/production/pos-server:lib/*" pos.server.PosServer
