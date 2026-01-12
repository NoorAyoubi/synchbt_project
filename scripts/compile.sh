#!/bin/bash
echo "Compiling SynchBT project..."
cd "$(dirname "$0")/.."

# Clean build directory
rm -rf build
mkdir -p build/classes

# Compile all Java files
find src/main/java -name "*.java" > sources.txt
javac -d build/classes -cp ".:lib/*" @sources.txt

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    rm sources.txt
else
    echo "Compilation failed!"
    rm sources.txt
    exit 1
fi