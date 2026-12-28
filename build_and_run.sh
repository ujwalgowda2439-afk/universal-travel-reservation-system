#!/usr/bin/env bash
set -e
mkdir -p out
cp -r src/main/resources/* out/
javac -cp "lib/*" -d out $(find src/main/java -name "*.java")
java -cp "out:lib/*" com.utrs.ui.UTRSApplication
