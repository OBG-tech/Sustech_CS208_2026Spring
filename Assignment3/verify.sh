#!/usr/bin/env bash
set -uo pipefail

cd "$(dirname "$0")"

SRC="src"
BIN="bin"
BF_BIN="$BIN/bruteforce"
DC_BIN="$BIN/closestpair"
GEN_BIN="$BIN/generator"
TC="testcases"
OUT="output"
BF_OUT="$OUT/bf"
DC_OUT="$OUT/dc"
TIME_DIR="time_analysis"
TIME_CSV="$TIME_DIR/time_data.csv"

PERF_SIZES=(1024 4096 16384 32768 65536 131072 262144)
RUNS=3

usage() {
    cat <<'EOF'
Usage: ./verify.sh [command]

Commands:
  clean        Remove bin/, output/, testcases/, time_analysis/
  compile      Compile all Java sources into bin/
  generate     Generate all test cases into testcases/
  correctness  Compare brute-force vs D&C on correctness cases
  time         Measure D&C performance, write time_analysis/time_data.csv
  summary      Print summary
  all          Run all steps (default)
EOF
}

step_clean() {
    echo "===== Step 1: Clean ====="
    rm -rf "$BIN" "$OUT" "$TC" "$TIME_DIR"
    mkdir -p "$BF_BIN" "$DC_BIN" "$GEN_BIN" "$BF_OUT" "$DC_OUT" "$TC" "$TIME_DIR"
    echo "Cleaned bin/, output/, testcases/ and time_analysis/"
}

step_compile() {
    echo "===== Step 2: Compile ====="
    javac -d "$BF_BIN"  "$SRC"/QReader.java "$SRC"/QWriter.java "$SRC"/BruteForce.java
    javac -d "$DC_BIN"  "$SRC"/QReader.java "$SRC"/QWriter.java "$SRC"/DivideConquer.java
    javac -d "$GEN_BIN" "$SRC"/QReader.java "$SRC"/QWriter.java "$SRC"/Generator.java
    echo "Compilation successful."
}

step_generate() {
    echo "===== Step 3: Generate test cases ====="
    local GEN
    GEN=(java -cp "$GEN_BIN" Generator)

    "${GEN[@]}" random          100  "$TC/random_100.txt"           1
    "${GEN[@]}" random         1000  "$TC/random_1000.txt"          2
    "${GEN[@]}" collinear       200  "$TC/collinear_200.txt"        3
    "${GEN[@]}" vertical_split  500  "$TC/vertical_split_500.txt"   4
    "${GEN[@]}" vertical_split 1000  "$TC/vertical_split_1000.txt"  5
    "${GEN[@]}" duplicate       500  "$TC/duplicates_500.txt"       6
    "${GEN[@]}" large_coords    600  "$TC/large_coords_600.txt"     7
    "${GEN[@]}" large_coords   1000  "$TC/large_coords_1000.txt"    8
    "${GEN[@]}" worstcase       800  "$TC/worstcase_strip_800.txt"  9
    "${GEN[@]}" worstcase      1000  "$TC/worstcase_strip_1000.txt" 10
    echo "Generated 10 correctness test cases in $TC/"

    for size in "${PERF_SIZES[@]}"; do
        "${GEN[@]}" performance "$size" "$TC/perf_${size}.txt" 42
    done
    echo "Generated ${#PERF_SIZES[@]} performance test cases in $TC/"
}

step_correctness() {
    echo "===== Step 4: Correctness verification ====="
    local pass_count=0 fail_count=0

    shopt -s nullglob
    local files=(
        "$TC"/random_*.txt
        "$TC"/collinear_*.txt
        "$TC"/vertical_split_*.txt
        "$TC"/duplicates_*.txt
        "$TC"/large_coords_*.txt
        "$TC"/worstcase_strip_*.txt
    )
    shopt -u nullglob

    for infile in "${files[@]}"; do
        local base bf_val dc_val result
        base="$(basename "$infile")"

        bf_val=$(java -cp "$BF_BIN" BruteForce "$infile" 2>/dev/null) || true
        dc_val=$(java -cp "$DC_BIN" DivideConquer "$infile" 2>/dev/null) || true

        if [ -z "$bf_val" ] || [ -z "$dc_val" ]; then
            echo "[ERROR] $base  (program failed to produce output)"
            fail_count=$((fail_count + 1))
            continue
        fi

        echo "$bf_val" > "$BF_OUT/${base%.txt}.out"
        echo "$dc_val" > "$DC_OUT/${base%.txt}.out"

        result=$(awk "BEGIN {
            d = $bf_val - $dc_val
            if (d < 0) d = -d
            print (d < 1e-9) ? \"PASS\" : \"FAIL\"
        }")

        if [ "$result" = "PASS" ]; then
            echo "[PASS] $base"
            pass_count=$((pass_count + 1))
        else
            echo "[FAIL] $base  (bf=$bf_val  dc=$dc_val)"
            fail_count=$((fail_count + 1))
        fi
    done

    echo ""
    echo "Correctness: $pass_count passed, $fail_count failed."
}

step_time() {
    echo "===== Step 5: Time measurement ====="
    echo "n,nlogn,time_avg_ms" > "$TIME_CSV"
    echo "Running n from ${PERF_SIZES[0]} to ${PERF_SIZES[-1]}..."

    for size in "${PERF_SIZES[@]}"; do
        local infile="$TC/perf_${size}.txt"
        local total_ms=0 run start_ns end_ns elapsed_ms avg_ms nlogn

        for run in $(seq 1 $RUNS); do
            start_ns=$(date +%s%N)
            java -cp "$DC_BIN" DivideConquer "$infile" > /dev/null
            end_ns=$(date +%s%N)
            elapsed_ms=$(( (end_ns - start_ns) / 1000000 ))
            total_ms=$((total_ms + elapsed_ms))
        done

        avg_ms=$((total_ms / RUNS))
        nlogn=$(awk "BEGIN { printf \"%.0f\", $size * log($size) / log(2) }")
        echo "$size,$nlogn,$avg_ms" >> "$TIME_CSV"
        printf "  n=%-8d  n*log2(n)=%-12d  avg=%dms\n" "$size" "$nlogn" "$avg_ms"
    done

    echo "Time data saved to $TIME_CSV"
}

step_summary() {
    echo ""
    echo "===== Summary ====="
    shopt -s nullglob
    local correct_files=("$TC"/random_*.txt "$TC"/collinear_*.txt
                         "$TC"/vertical_split_*.txt "$TC"/duplicates_*.txt
                         "$TC"/large_coords_*.txt "$TC"/worstcase_strip_*.txt)
    local perf_files=("$TC"/perf_*.txt)
    shopt -u nullglob

    echo "Correctness test cases: ${#correct_files[@]}"
    echo "Performance test cases: ${#perf_files[@]}"

    if [ -f "$TIME_CSV" ]; then
        echo ""
        echo "Time Analysis Results:"
        column -t -s',' "$TIME_CSV" 2>/dev/null || cat "$TIME_CSV"
    fi

    echo ""
    echo "All correctness tests completed. See $TIME_CSV for n log n verification."
}

case "${1:-all}" in
    clean)       step_clean ;;
    compile)     step_compile ;;
    generate)    step_generate ;;
    correctness) step_correctness ;;
    time)        step_time ;;
    summary)     step_summary ;;
    all)
        step_clean
        step_compile
        step_generate
        step_correctness
        step_time
        step_summary
        ;;
    -h|--help|help) usage ;;
    *) usage; exit 1 ;;
esac
