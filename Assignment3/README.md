# CS208 Lab Assignment 3: Closest Pair of Points

## Quick Start

```bash
chmod +x verify.sh
./verify.sh all
```

## Step-by-Step

```bash
./verify.sh clean        # Remove generated files (bin/, output/, testcases/, time_analysis/)
./verify.sh compile      # Compile Java sources
./verify.sh generate     # Create all test cases
./verify.sh correctness  # Run brute-force vs D&C comparison
./verify.sh time         # Measure performance, write time_analysis/time_data.csv
./verify.sh summary      # Print final summary
```

## Manual Execution

```bash
# Divide-and-conquer (file input)
java -cp bin/closestpair DivideConquer testcases/random_100.txt

# Brute-force (stdin)
echo "4
0.0 0.0
2.0 3.0
5.0 1.0
1.0 2.0" | java -cp bin/bruteforce BruteForce
```

## Project Structure

```
Assignment3/
├── src/                   Source files
│   ├── DivideConquer.java  O(n log n) closest pair
│   ├── BruteForce.java     O(n²) reference implementation
│   ├── Generator.java      Test case generator
│   ├── QReader.java        Fast buffered input
│   └── QWriter.java        Buffered output
├── bin/                   Compiled class files (generated)
├── testcases/             Input files (generated)
├── output/                Program outputs (generated)
├── time_analysis/         Performance CSV (generated)
├── README.md
└── verify.sh              Automated verification script
```

## Algorithm

The divide-and-conquer algorithm achieves O(n log n) by:

1. **Pre-sort** all points by x-coordinate once.
2. **Recurse**: split into left/right halves, get δ_L and δ_R; δ = min(δ_L, δ_R).
3. **Merge**: maintain a y-sorted index array as a side effect of recursion (same idea as merge sort), avoiding a re-sort at each level — this is what makes it O(n log n) instead of O(n log² n).
4. **Strip check**: collect points within δ of the split line (already y-sorted); for each point, check at most 7 successors. The bound of 7 follows from packing: a 2δ×δ rectangle can hold at most 8 points each at distance ≥ δ from others.

Complexity: T(n) = 2T(n/2) + O(n) → **O(n log n)**.

## Test Case Categories

| Category | Files | Purpose |
|---|---|---|
| Random | `random_100.txt`, `random_1000.txt` | General correctness, all four quadrants |
| Collinear | `collinear_200.txt` | All points on y=0; tests degenerate strip |
| Vertical split | `vertical_split_500.txt`, `vertical_split_1000.txt` | Many points at nearly the same x; stresses strip robustness |
| Duplicate | `duplicates_500.txt` | Identical coordinates; expected distance = 0 |
| Large coordinates | `large_coords_600.txt`, `large_coords_1000.txt` | Coordinates up to 10⁹; tests numerical stability with `double` |
| Worst-case strip | `worstcase_strip_800.txt`, `worstcase_strip_1000.txt` | Two-column grid where the strip captures all n points at every level |
| Performance | `perf_1024.txt` … `perf_262144.txt` | n = 2^10 to 2^18 for scalability analysis |

## Time Experiment Setup

The script runs `DivideConquer` 3 times per size and records the average wall time (including JVM startup). Results are written to `time_analysis/time_data.csv` with columns:

| Column | Description |
|--------|-------------|
| `n` | Number of input points |
| `nlogn` | Theoretical n·log₂(n) value |
| `time_avg_ms` | Average execution time (ms) |

Expected result: `time_avg_ms / nlogn` should be approximately constant, confirming O(n log n) growth.
