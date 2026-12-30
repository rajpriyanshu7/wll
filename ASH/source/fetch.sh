#!/bin/bash
set -eu
cd assets
for f in hi-mr-ur.tzf en-ru-uk.tzf silero_vad.onnx; do curl -fsSL "https://dkaraush.github.io/tinyasr/models/$f.gz" -o "$f.gz"; gzip -df "$f.gz"; done
curl -fsSL https://dkaraush.github.io/tinyasr/web/tinyasr.wasm -O
sha256sum -c checksums
