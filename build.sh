#!/bin/bash
#
# Build the game, in the folder 'build'.
# Needs a JDK, Processing and Minim:
# run './download_processing.sh' and './download_minim.sh' first
#
# Usage, from the project root:
#
#   ./build.sh
#   java -cp "build/*" black_box
set -e

for folder in processing-4.3 minim
do
  if [ ! -e "${folder}" ]
  then
    echo "Folder '${folder}' not found, run './download_processing.sh' and './download_minim.sh' first"
    exit 1
  fi
done

# Processing needs the sketch in a folder with the same name.
# Only use the sounds that the game plays
rm -rf build
mkdir -p build/sketch/black_box/data
cp docs/game/game.pde build/sketch/black_box/black_box.pde
cp docs/game/data/240313__greenvwbeetle__marble-drop.wav docs/game/data/334223__jradcoolness__marble-rolling.wav build/sketch/black_box/data/
./processing-4.3/processing-java --sketch="${PWD}/build/sketch/black_box" --output="${PWD}/build/classes" --force --build

cp processing-4.3/core/library/core.jar minim/library/*.jar build/
jar --create --file build/black_box.jar --main-class black_box -C build/classes black_box.class -C build/sketch/black_box data
