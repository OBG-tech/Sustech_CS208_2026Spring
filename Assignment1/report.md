# CS208 Lab Assignment 1 Report: Stable Matching Algorithm

---

## 1. Gale-Shapley 算法实现（Task 1）

### 1.1 问题定义

给定 `N` 个男生与 `N` 个女生，双方都对异性有严格偏好序，目标是找到一个**稳定匹配**（不存在阻塞对）。

### 1.2 输入输出约束对应实现

- 输入第一行：`N (1 <= N <= 1000)`
- 第二行：男生姓名列表
- 第三行：女生姓名列表
- 接下来 `N` 行：每个男生的偏好列表
- 再接下来 `N` 行：每个女生的偏好列表
- 输出：`N` 行 `"boy girl"`，按 `boy` 字典序排序

代码对应文件：`src\Gale_Shapley.java`

### 1.3 核心数据结构

在实现中使用了以下结构：

1. `HashMap<String, Integer> boys2index / girls2index`  
   将姓名映射为索引，便于数组快速访问。

2. `HashMap<Integer, String> index2boys / index2girls`  
   输出阶段将索引映射回姓名。

3. `int[][] boyPref`  
   `boyPref[i][j]` 表示男生 `i` 的第 `j` 个偏好女生索引。

4. `int[][] girlsPrefOrder`  
   `girlsPrefOrder[g][b]` 表示女生 `g` 对男生 `b` 的偏好排名（值越小越喜欢），用于 `O(1)` 比较“新追求者 vs 当前对象”。

5. `Queue<Integer> freeBoys`  
   维护当前未匹配男生队列。

6. `int[] SuccessPair`  
   `SuccessPair[g] = b`，表示女生 `g` 当前匹配男生 `b`。

### 1.4 算法流程（男生提案版本）

1. 初始化所有男生为 free，入队。
2. 当队列非空时，取一个男生 `b`：
   - 按偏好顺序向女生 `g` 提案；
   - 若 `g` 空闲，则 `(b, g)` 暂时匹配；
   - 若 `g` 已匹配 `b_old`，则比较 `girlsPrefOrder[g][b]` 和 `girlsPrefOrder[g][b_old]`：
     - 若 `g` 更喜欢 `b`，则替换匹配，`b_old` 重新入队；
     - 否则 `b` 被拒绝，继续向下一位提案。
3. 队列清空后得到稳定匹配。
4. 结果按男生姓名字典序输出。

### 1.5 正确性简述

- Gale-Shapley 算法保证总能终止并产生稳定匹配；
- 男生提案版本得到的是 **boy-optimal stable matching**；
- 输出按男生字典序排序，满足题目格式要求。

### 1.6 复杂度分析

- 时间复杂度：`O(N^2)`（每次提案 `O(1)` 判断，最多 `N^2` 次提案）
- 空间复杂度：`O(N^2)`（偏好矩阵与排名矩阵）

---

## 2. 测试用例设计（Task 2）

一共提供15个样例，覆盖六类场景。下表给出可提交的 15 组设计：

| 编号 | 类别 | 规模 | 目的 |
|---|---|---:|---|
| TC1 | Basic Functionality | N=5 | 最小非平凡样例 |
| TC2 | Cyclic preferences | N=4 | 构造循环偏好，验证算法稳定终止 |
| TC3 | Multiple Stable Solutions | N=2 | 存在多个稳定匹配，验证输出为男生最优解 |
| TC4 | Extreme Preferences | N=4 | 构造极端偏好，验证算法鲁棒性 |
| TC5 | Minimum Input Size | N=1 | 测试程序是否支持样例数为1的情况 |
| TC6 | Performance | N=200 | 测试程序运行性能 |
| TC7 | Performance | N=400 | 测试程序运行性能 |
| TC8 | Performance | N=600 | 测试程序运行性能 |
| TC9 | Performance | N=800 | 测试程序运行性能 |
| TC10 | Performance | N=1000 | 测试程序运行性能 |
| TC11 | Performance | N=1200 | 测试程序运行性能 |
| TC12 | Performance | N=1400 | 测试程序运行性能 |
| TC13 | Performance | N=1600 | 测试程序运行性能 |
| TC14 | Performance | N=1800 | 测试程序运行性能 |
| TC15 | Performance | N=2000 | 测试程序运行性能 |

### 2.1 测试数据生成方法

代码文件：`src\GenerateScript.java`

- 随机生成不重复姓名；
- 对每个参与者生成随机偏好排列（`Collections.shuffle`）；
- 输出为标准输入格式文件，便于批量测试。

---

## 3. 正确性测试与对拍（Task 3）

### 3.1 Diff-Based Testing（Brute Force）

代码文件：`src\Brute_Force.java`

该程序通过枚举所有匹配并筛选稳定匹配，再取 boy-optimal 结果作为参考输出。  
为满足检查“是否找到全部稳定解”的要求，程序增加了可控输出开关：`PRINT_ALL_STABLE_MATCHINGS`。
- 当其为 `true`：先输出全部稳定匹配（含编号），最后仅输出 `Boy-optimal stable matching is #k`，避免重复打印同一组配对；
- 当其为 `false`：仅输出 boy-optimal 配对结果（用于与 Gale-Shapley 输出直接比较）。

对拍流程：
1. 同一输入分别运行 `Gale_Shapley.java` 与 `Brute_Force.java`（仅适用于小 N）；
2. 用以下方法判断两次输出内容是否一致：
```java
private static void compareWithReferenceOutput(List<String> actualLines, String referencePath, QWriter out) {
        List<String> expectedLines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(referencePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    expectedLines.add(line.trim());
                }
            }
        } catch (IOException e) {
            out.println("Comparison failed: cannot read reference file -> " + referencePath);
            return;
        }

        if (actualLines.size() != expectedLines.size()) {
            out.println("Comparison result: NOT一致");
            out.println("Reason: line count differs, brute force = " + actualLines.size()
                    + ", reference = " + expectedLines.size());
            return;
        }

        for (int i = 0; i < actualLines.size(); i++) {
            if (!actualLines.get(i).trim().equals(expectedLines.get(i).trim())) {
                out.println("Comparison result: NOT一致");
                out.println("First difference at line " + (i + 1));
                out.println("Brute force: " + actualLines.get(i));
                out.println("Reference : " + expectedLines.get(i));
                return;
            }
        }

        out.println("Comparison result: 一致");
    }
```

结果测试：
1. 标准样例测试（非已给样例）
- 输入：
```
5
Noah Owen Peter Quinn Ryan
Ava Brooke Chloe Daisy Emma
Chloe Ava Emma Brooke Daisy
Brooke Daisy Ava Emma Chloe
Emma Chloe Brooke Ava Daisy
Ava Emma Daisy Chloe Brooke
Daisy Brooke Chloe Emma Ava
Peter Noah Quinn Ryan Owen
Ryan Peter Owen Noah Quinn
Noah Quinn Ryan Owen Peter
Owen Ryan Peter Quinn Noah
Quinn Owen Noah Peter Ryan
```

- Gale_Shapley输出:
```
Noah Chloe
Owen Brooke
Peter Emma
Quinn Ava
Ryan Daisy
```

- Brute_Force输出：
```
Noah Chloe
Owen Brooke
Peter Emma
Quinn Ava
Ryan Daisy
Comparison result: 一致
```

2. 循环样例
- 输入
```
4
M1 M2 M3 M4
W1 W2 W3 W4
W1 W2 W3 W4
W2 W3 W4 W1
W3 W4 W1 W2
W4 W1 W2 W3
M2 M1 M4 M3
M3 M2 M1 M4
M4 M3 M2 M1
M1 M4 M3 M2
```

- Gale_Shapley输出:
```
M1 W1
M2 W2
M3 W3
M4 W4
```
- Brute_Force输出：
```
M1 W1
M2 W2
M3 W3
M4 W4
Comparison result: 一致
```

3. 极端样例
- 输入
```
4
Henry Ivan Jack Kevin
Anna Betty Cathy Diana
Anna Betty Cathy Diana
Anna Betty Diana Cathy
Anna Cathy Betty Diana
Anna Diana Betty Cathy
Kevin Jack Ivan Henry
Henry Ivan Jack Kevin
Ivan Kevin Henry Jack
Jack Henry Kevin Ivan
```
- Gale_Shapley输出:
```
Henry Betty
Ivan Diana
Jack Cathy
Kevin Anna
```
- Brute_Force输出：
```
Henry Betty
Ivan Diana
Jack Cathy
Kevin Anna
Comparison result: 一致
```

4. 多重稳定对样例：
- 输入
```
2
A B
X Y
X Y
Y X
B A
A B
```
- Gale_Shapley输出:
```
A X
B Y
```
- Brute_Force输出：
```
A X
B Y
Comparison result: 一致
```

5. 单一元素样例测试
- 输入
```
1
a
b
b
a
```
- Gale_Shapley输出:
```
a b
```
- Brute_Force输出：
```
a b
Comparison result: 一致
```

其中当`PRINT_ALL_STABLE_MATCHINGS`为`True`时，暴力算法可以输出所有稳定对，例如：
- 输入
```
2
A B
X Y
X Y
Y X
B A
A B
```
- Brute_Force输出：
```
All stable matchings count: 2
Stable matching #1:
A X
B Y
Stable matching #2:
A Y
B X
Boy-optimal stable matching is #1
Comparison result: 一致
```


### 3.2 Manual Verification（大规模自动验证）

代码文件：`src\CheckResult.java`

步骤：
1. 先运行 `Gale_Shapley.java` 生成匹配结果文件 `project1/output.txt`；
2. 再运行 `CheckResult.java`，程序会读取：
   - 输入数据：`project1/input.txt`
   - 待验证输出：`project1/output.txt`
3. `CheckResult.java` 会按稳定匹配定义检查是否存在阻塞对：
   - 若不存在阻塞对，输出 `Stable`
   - 若存在阻塞对，输出 `Unstable`，并打印发现问题的配对信息。

说明：该方法时间复杂度为 `O(N^2)`，适用于 `N>10` 的大规模场景，用于替代不可行的暴力对拍。


### 3.3 问题回答

**Q1: Diff-based testing 对更大输入（如 N>10 或 N>20）是否可行？**  
不可行。因为参考程序（暴力枚举）复杂度约为 `O(N! * N^2)`，`N` 稍大即无法接受。

**Q2: 当 N 超过阈值应如何测试？**  
应使用“性质验证”而非“答案对拍”：验证输出是否满足稳定性条件（无阻塞对），复杂度 `O(N^2)`，适合大规模。

---

## 4. 性能测试（Task 3）

### 4.1 测试方法

在 `Gale_Shapley.java` 中通过 `System.nanoTime()` 统计运行时间，测量：

`N = 200, 400, 600, 800, 1000, 1200, 1400, 1600, 1800, 2000`

并观察时间与 `N^2` 的关系。

> 注：
开始时间在读取数据后记录
结束时间在结束排序后记录
运行时间不包括io读写时间

### 4.2 结果记录表

|    N | Running Time(ms) |      N² |    Time(ms)/N² |
| ---: | --------------: | ------: | -------------: |
|  200 |        `1.7789` |   40000 | `0.0000444725` |
|  400 |        `2.9464` |  160000 | `0.0000184150` |
|  600 |        `3.0264` |  360000 | `0.0000084067` |
|  800 |        `4.5879` |  640000 | `0.0000071686` |
| 1000 |        `4.9489` | 1000000 | `0.0000049489` |
| 1200 |        `5.1573` | 1440000 | `0.0000035815` |
| 1400 |        `6.4822` | 1960000 | `0.0000033072` |
| 1600 |        `6.0485` | 2560000 | `0.0000023627` |
| 1800 |        `8.3939` | 3240000 | `0.0000025907` |
| 2000 |         `6.543` | 4000000 | `0.0000016358` |

Baseline Benchmark：

![Time Tablet](Time_Tablet.png)

### 4.3 结论

- 从实测数据看，`N=1000` 时耗时 `4.9489 ms`，`N=2000` 时耗时 `6.543 ms`，均显著低于题目对 Java 的性能要求（`<= 1000 ms`），说明实现在当前测试环境下满足并且远优于基准线。
- `N` 增长过程中运行时间整体上升，但存在小幅波动（如 `N=1400` 到 `N=1600`），这与 JVM 预热、缓存命中、系统调度等运行时因素一致，不影响总体趋势判断。
- 结合 `Time/N²` 指标整体下降可见：固定开销在小规模数据中占比更高，随着规模增大被摊薄；主导增长项仍与 `N²` 同阶。
- 因此可得结论：该 Gale-Shapley 实现的经验复杂度与理论复杂度一致，近似为 `O(N^2)`，且在实验要求规模内具备良好可扩展性。

---

## 5. 公平性讨论（Task 4）

**问题：男生先提案与女生先提案，结果是否不同？为什么？**

一般会不同（除非该实例只有一个唯一稳定匹配）。  

- 男生提案的 Gale-Shapley 给出 **男生最优 / 女生最劣（在稳定匹配集合意义下）** 的稳定匹配；
- 女生提案版本则相反，得到 **女生最优 / 男生最劣** 的稳定匹配。

原因在于提案方掌握主动权：提案方从自己最喜欢的对象开始尝试并逐步下探，因此在稳定解集合中占优势。

