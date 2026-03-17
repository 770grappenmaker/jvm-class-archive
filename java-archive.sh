#!/usr/bin/env bash

set -euo pipefail

FILE="${1:-original.png}"
OUTPUT_DIR="$(dirname "$FILE")"
BASE_NAME="$(basename "$FILE")"
FILE_NAME="${BASE_NAME%.*}"
OUT_HEX_FILE="${OUTPUT_DIR}/${FILE_NAME}.hex"
OUT_CLASS_FILE="${OUTPUT_DIR}/${FILE_NAME}.class"
FILE_SIZE="$(<"$FILE" wc -c)"

export FILE_NAME_LENGTH_HEX="$(printf '%04x' "$(printf '%s' "$FILE_NAME" | wc -c)")"
export FILE_NAME_HEX="$(printf '%s' "$FILE_NAME" | xxd -ps -c 0)"
export FILE_LENGTH_HEX="$(printf '%08x' "$FILE_SIZE")"
export FILE_HEX="$(xxd -ps -c 0 "$FILE")"

envsubst < base-archive > "$OUT_HEX_FILE"
grep -o '^[^#]*' "$OUT_HEX_FILE" | xxd -r -ps > "$OUT_CLASS_FILE"