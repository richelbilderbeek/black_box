#!/bin/bash
#
# Build and test the game and measure the code coverage.
# Fails if a test fails, or if the code coverage is below 100%.
#
# Needs, on Debian and Ubuntu:
#
#   sudo apt install default-jdk junit4 libjacoco-java xauth xvfb
#   ./download_processing.sh
#   ./download_minim.sh
#
# Usage, from the project root:
#
#   ./test.sh
set -e

./build.sh

jars=/usr/share/java
minim="build/jl1.0.1.jar:build/jsminim.jar:build/minim.jar:build/mp3spi1.9.5.jar:build/tritonus_aos.jar:build/tritonus_share.jar"
libraries="build/core.jar:${minim}:${jars}/junit4.jar:${jars}/hamcrest.jar"
jacoco="${jars}/org.jacoco.core.jar:${jars}/asm.jar:${jars}/asm-commons.jar:${jars}/asm-tree.jar"

mkdir -p build/tests
javac -Xlint:all -d build/tests -cp "build/classes:${libraries}:${jacoco}" tests/*.java

# The agent measures which code is run
(cd build/tests && jar --extract --file "${jars}/org.jacoco.agent.jar" jacocoagent.jar)
xvfb-run --auto-servernum --server-args="-screen 0 1280x1024x24" \
  java "-javaagent:build/tests/jacocoagent.jar=destfile=build/jacoco.exec,includes=black_box" \
  -cp "build/tests:build/black_box.jar:${libraries}:${jacoco}" \
  org.junit.runner.JUnitCore black_box_test

java -cp "build/tests:${jacoco}" coverage_report \
  build/jacoco.exec build/classes/black_box.class \
  build/classes/source/black_box.java docs/game/game.pde build/lcov.info
