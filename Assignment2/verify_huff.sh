#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

BIN_DIR="bin"
COMPRESSOR_DIR="$BIN_DIR/compressor"
DECOMPRESSOR_DIR="$BIN_DIR/decompressor"
OUTPUT_DIR="output_huff"
TESTCASE_DIR="testcases"

usage() {
    cat <<'EOF'
Usage: ./verify_huff.sh [command]

Commands:
  clean       Remove bin/ and output_huff/, then recreate empty directories
  make        Compile Compressor to bin/compressor/ and Decompressor to bin/decompressor/
  compress    Compress all non-.huff files in testcases/ to output_huff/*.huff
  decompress  Decompress output_huff/*.huff files to output_huff/decoded_*
  verify      Compare testcases/* with output_huff/decoded_* byte by byte
  all         Run clean, make, compress, decompress, verify

Default:
  ./verify_huff.sh is the same as ./verify_huff.sh all
EOF
}

clean() {
    echo "===== Step 1: Clean ====="
    rm -rf "$BIN_DIR" "$OUTPUT_DIR"
    mkdir -p "$COMPRESSOR_DIR" "$DECOMPRESSOR_DIR" "$OUTPUT_DIR"
    echo "Clean finished"
}

make_targets() {
    echo "===== Step 2: Compile ====="
    mkdir -p "$COMPRESSOR_DIR" "$DECOMPRESSOR_DIR"
    javac -d "$COMPRESSOR_DIR" src/Compressor.java
    javac -d "$DECOMPRESSOR_DIR" src/Decompressor.java
    echo "Compile finished"
}

collect_test_files() {
    mapfile -d '' TEST_FILES < <(find "$TESTCASE_DIR" -maxdepth 1 -type f ! -name '*.huff' -print0 | sort -z)
}

compress_files() {
    echo "===== Step 3: Compress ====="
    mkdir -p "$OUTPUT_DIR"
    collect_test_files
    for input_file in "${TEST_FILES[@]}"; do
        file_name="$(basename "$input_file")"
        huff_file="$OUTPUT_DIR/$file_name.huff"
        echo "Compressing $input_file"
        java -cp "$COMPRESSOR_DIR" Compressor "$input_file" "$huff_file"
    done
}

decompress_files() {
    echo "===== Step 4: Decompress ====="
    mkdir -p "$OUTPUT_DIR"
    collect_test_files
    for input_file in "${TEST_FILES[@]}"; do
        file_name="$(basename "$input_file")"
        huff_file="$OUTPUT_DIR/$file_name.huff"
        decoded_file="$OUTPUT_DIR/decoded_$file_name"
        echo "Decompressing $huff_file to $decoded_file"
        java -cp "$DECOMPRESSOR_DIR" Decompressor "$huff_file" "$decoded_file"
    done
}

verify_files() {
    echo "===== Step 5: Verification ====="
    local all_passed=1
    collect_test_files
    for input_file in "${TEST_FILES[@]}"; do
        file_name="$(basename "$input_file")"
        decoded_file="$OUTPUT_DIR/decoded_$file_name"
        if cmp -s "$input_file" "$decoded_file"; then
            echo "[Pass] $file_name vs decoded_$file_name"
        else
            echo "[Fail] $file_name vs decoded_$file_name"
            all_passed=0
        fi
    done

    echo "===== DONE ====="
    if [[ "$all_passed" -ne 1 ]]; then
        exit 1
    fi
}

case "${1:-all}" in
    clean)
        clean
        ;;
    make)
        make_targets
        ;;
    compress)
        compress_files
        ;;
    decompress)
        decompress_files
        ;;
    verify)
        verify_files
        ;;
    all)
        clean
        make_targets
        compress_files
        decompress_files
        verify_files
        ;;
    -h|--help|help)
        usage
        ;;
    *)
        usage
        exit 1
        ;;
esac
