#!/bin/bash

# Typing Speed Game - Compilation and Execution Script
# This script compiles and runs the Typing Speed Game

echo "Typing Speed Game - Typulse"
echo "=========================="
echo ""

# Check if Java is installed
if ! command -v javac &> /dev/null; then
    echo "Error: Java compiler (javac) not found. Please install Java Development Kit (JDK)."
    exit 1
fi

if ! command -v java &> /dev/null; then
    echo "Error: Java runtime (java) not found. Please install Java Development Kit (JDK)."
    exit 1
fi

echo "Compiling TypingSpeedGame.java..."
javac TypingSpeedGame.java

if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo ""
    echo "Starting Typing Speed Game..."
    echo "Enjoy improving your typing skills!"
    echo ""
    java TypingSpeedGame
else
    echo "Compilation failed. Please check for errors."
    exit 1
fi