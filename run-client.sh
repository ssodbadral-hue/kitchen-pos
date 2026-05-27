#!/bin/bash
DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$DIR"
mkdir -p pos-client/out/production/pos-client
find pos-client/src -name "*.java" > /tmp/pos_client_sources.txt
javac -cp "lib/*" -d pos-client/out/production/pos-client @/tmp/pos_client_sources.txt
if [ $? -ne 0 ]; then echo "Compilation failed"; exit 1; fi
java -cp "pos-client/out/production/pos-client:lib/*" pos.client.PosClient
