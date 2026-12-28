#!/bin/bash
# Create the itch.io HTML5 build of Black Box (the version without libraries)
# in the folder itch_build.
#
# Usage, from the root of the repository:
#
#   ./scripts/create_itch_build.sh
set -e
rm -rf itch_build
mkdir itch_build
curl -sSL -o itch_build/processing.min.js \
  https://cdnjs.cloudflare.com/ajax/libs/processing.js/1.6.6/processing.min.js
{
  cat <<'HTML'
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <title>Black Box</title>
  <script src="processing.min.js"></script>
  <style>
    html, body { margin: 0; background: #000; }
    canvas { display: block; margin: 0 auto; }
  </style>
</head>
<body>
<script type="application/processing" data-processing-target="game">
HTML
  cat docs/game_without_libraries/game_without_libraries.pde
  cat <<'HTML'
</script>
<canvas id="game" tabindex="0"></canvas>
</body>
</html>
HTML
} > itch_build/index.html
echo "Created itch_build/index.html"
