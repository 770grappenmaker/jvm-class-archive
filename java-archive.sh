#!/usr/bin/env bash

set -euo pipefail

FILE="${1:-original.png}"
OUTPUT_DIR="$(dirname "$FILE")"
BASE_NAME="$(basename "$FILE")"
FILE_NAME="${BASE_NAME%.*}"
#OUT_HEX_FILE="${OUTPUT_DIR}/${FILE_NAME}.hex"
CLASS_FILE="${FILE_NAME}.class"
OUT_CLASS_FILE="${OUTPUT_DIR}/${CLASS_FILE}"
FILE_SIZE="$(<"$FILE" wc -c)"

export CLASS_FILE_LENGTH_HEX="$(printf '%04x' "$(printf '%s' "$CLASS_FILE" | wc -c)")"
export CLASS_FILE_HEX="$(printf '%s' "$CLASS_FILE" | xxd -ps -c 0)"
export FILE_NAME_LENGTH_HEX="$(printf '%04x' "$(printf '%s' "$FILE_NAME" | wc -c)")"
export FILE_NAME_HEX="$(printf '%s' "$FILE_NAME" | xxd -ps -c 0)"
export FILE_LENGTH_HEX="$(printf '%08x' "$FILE_SIZE")"
export FILE_HEX="$(xxd -ps -c 0 "$FILE")"

envsubst < "$(dirname "$(realpath "$0")")/base-archive.min" | xxd -r -ps > "$OUT_CLASS_FILE"
#envsubst < "$(dirname "$(realname "$0")")/base-archive.min" > "$OUT_HEX_FILE"
#grep -o '^[^#]*' "$OUT_HEX_FILE" | xxd -r -ps > "$OUT_CLASS_FILE"