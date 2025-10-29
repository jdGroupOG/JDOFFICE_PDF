#!/usr/bin/env bash
set -e
TESSDIR="app/src/main/assets/tessdata"
mkdir -p "$TESSDIR"
echo "Downloading eng.traineddata into $TESSDIR"
curl -L -o "$TESSDIR/eng.traineddata" "https://github.com/tesseract-ocr/tessdata_best/raw/main/eng.traineddata"
echo "Done. Remember to commit the file (large ~20-60MB)."