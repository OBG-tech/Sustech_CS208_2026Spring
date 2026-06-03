# CS208 Lab Assignment 3：最近点对问题

## 快速开始

```bash
chmod +x verify.sh
./verify.sh all
```

## 分步执行

```bash
./verify.sh clean        # 清理 bin/, output/, testcases/, time_analysis/
./verify.sh compile      # 编译 Java 源码
./verify.sh generate     # 生成所有测试用例
./verify.sh correctness  # 暴力算法 vs 分治算法正确性对比
./verify.sh time         # 性能测试，输出 time_analysis/time_data.csv
./verify.sh summary      # 打印汇总
```

## 手动运行

```bash
# 分治算法（文件输入）
java -cp bin/closestpair DivideConquer testcases/random_100.txt

# 暴力算法（标准输入）
echo "4
0.0 0.0
2.0 3.0
5.0 1.0
1.0 2.0" | java -cp bin/bruteforce BruteForce
```

## 项目结构

```
Assignment3/
├── src/
│   ├── DivideConquer.java   O(n log n) 分治算法
│   ├── BruteForce.java      O(n²) 暴力对照算法
│   ├── Generator.java       测试用例生成器
│   ├── QReader.java         快速缓冲输入
│   └── QWriter.java         缓冲输出
├── bin/                     编译产物（自动生成）
├── testcases/               输入文件（自动生成）
├── output/                  程序输出（自动生成）
├── time_analysis/           性能 CSV（自动生成）
├── README.md
└── verify.sh                自动化验证脚本
```

## 算法说明

分治算法通过以下方式实现 O(n log n)：

1. **预排序**：按 x 坐标对所有点排序一次，后续不再修改。
2. **递归**：将点集分为左右两半，分别递归求 δ_L 和 δ_R，取 δ = min(δ_L, δ_R)。
3. **归并维护 y 序**：递归返回时将左右两半的 y 序归并（类似归并排序），避免每层重新排序——这是复杂度为 O(n log n) 而非 O(n log² n) 的关键。
4. **Strip 检查**：收集距分割线 x 距离 < δ 的点（已按 y 排好序），对每个点最多检查后面 7 个。7 的上限由几何性质保证：2δ×δ 矩形内任意两点距离 ≥ δ，最多能放 8 个点。

递推关系：T(n) = 2T(n/2) + O(n)归并 + O(n)strip = **O(n log n)**。

## 测试用例说明

| 类别 | 文件名 | 目的 |
|------|--------|------|
| 随机点 | `random_100.txt`, `random_1000.txt` | 验证四象限下的通用正确性 |
| 共线点 | `collinear_200.txt` | 所有点在 y=0，测试退化情况下的 strip |
| 竖向分割 | `vertical_split_500.txt`, `vertical_split_1000.txt` | 大量点 x 坐标接近，测试 strip 鲁棒性 |
| 重复点 | `duplicates_500.txt` | 存在重复坐标，期望最小距离 = 0 |
| 大坐标 | `large_coords_600.txt`, `large_coords_1000.txt` | 坐标最大 10⁹，验证 double 数值稳定性 |
| 最坏情况 | `worstcase_strip_800.txt`, `worstcase_strip_1000.txt` | 两列格点使每层 strip 包含全部 n 个点 |
| 性能测试 | `perf_1024.txt` … `perf_262144.txt` | n = 2^10 到 2^18，用于可扩展性分析 |

## 性能实验说明

脚本对 n = 2^10, 2^12, 2^14, 2^15, 2^16, 2^17, 2^18 各运行 DivideConquer 3 次，取平均运行时间（含 JVM 启动时间），结果写入 `time_analysis/time_data.csv`，列含义如下：

| 列名 | 说明 |
|------|------|
| `n` | 输入点数 |
| `nlogn` | 理论值 n·log₂(n) |
| `time_avg_ms` | 平均运行时间（毫秒） |

若算法满足 O(n log n)，则 `time_avg_ms / nlogn` 应近似为常数。
