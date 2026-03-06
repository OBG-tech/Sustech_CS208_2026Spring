# Brute_Force.java 代码分析报告

## 1. 算法概述

`Brute_Force.java` 采用**暴力枚举**方式求解稳定匹配问题（Stable Matching Problem）。

核心思路分三步：
1. 枚举所有 $N!$ 种男女配对排列
2. 对每种排列使用稳定性检验函数 `isStable` 判断是否为稳定匹配
3. 从所有稳定匹配中选出 **boy-optimal（男生最优）** 稳定匹配作为最终输出

> **boy-optimal 稳定匹配**：在所有合法稳定匹配中，每个男生都同时配到了他所能得到的最优伴侣。根据稳定匹配理论，该匹配是唯一的，且与 Gale-Shapley 算法（男生提议版本）的输出完全一致。

---

## 2. 数据结构设计

### 2.1 名字与索引的双向映射

```java
HashMap<String, Integer> boys2index;   // 男生名字 → 索引
HashMap<String, Integer> girls2index;  // 女生名字 → 索引
HashMap<Integer, String> index2boys;   // 索引 → 男生名字
HashMap<Integer, String> index2girls;  // 索引 → 女生名字
```

将名字字符串转换为整数索引，便于在二维数组中高效存取偏好信息。输入时建立映射，输出时反向还原。

### 2.2 偏好排名矩阵

```java
int[][] boyPrefOrder;    // boyPrefOrder[i][j]  = k：男生 i 对女生 j 的偏好排名为 k（0 = 最优）
int[][] girlsPrefOrder;  // girlsPrefOrder[i][j] = k：女生 i 对男生 j 的偏好排名为 k（0 = 最优）
```

与 `Gale_Shapley.java` 中存储偏好**列表**不同，此处存储偏好**排名**，使得稳定性判断中的比较可在 $O(1)$ 时间内完成。

| 对比项 | `Gale_Shapley.java` | `Brute_Force.java` |
|--------|---------------------|--------------------|
| `boyPref[i][j]` 含义 | 男生 i 第 j 喜欢的女生**索引** | 男生 i 对女生 j 的偏好**排名** |
| 查询"男生i对女生j的喜好程度" | 需要线性扫描 | $O(1)$ 直接访问 |

---

## 3. 输入读取

### 3.1 读取人名建立映射

```java
for (int i = 0; i < num; i++) {
    String boy = in.next();
    boys2index.put(boy, i);   // 例："Victor" → 0
    index2boys.put(i, boy);   // 例：0 → "Victor"
}
```

按输入顺序依次为男生/女生分配从 0 开始的连续索引。

### 3.2 读取偏好列表，转换为偏好排名矩阵

```java
for (int i = 0; i < num; i++) {          // i：第 i 个男生
    for (int j = 0; j < num; j++) {      // j：偏好顺序（0 = 最喜欢）
        String girl = in.next();
        int girlIndex = girls2index.get(girl);
        boyPrefOrder[i][girlIndex] = j;  // 记录排名
    }
}
```

**示例**：男生 0 的偏好列表为 `Bertha Amy Clare`，读取后：

| | Amy(0) | Bertha(1) | Clare(2) |
|---|---|---|---|
| `boyPrefOrder[0][j]` | 1 | 0 | 2 |

即 Bertha 排名 0（最优），Amy 排名 1，Clare 排名 2（最差）。女生偏好读取逻辑完全对称。

---

## 4. 暴力枚举主逻辑

### 4.1 排列的语义定义

```java
int[] perm = new int[num];
for (int i = 0; i < num; i++) perm[i] = i;
// perm[i] = j 含义：男生 i 与女生 j 配对
```

将问题建模为：对女生索引数组 `[0, 1, ..., N-1]` 进行全排列，每种排列即为一种完整的匹配方案。

### 4.2 收集所有稳定匹配

```java
List<int[]> stableMatchings = new ArrayList<>();
do {
    if (isStable(perm, num, boyPrefOrder, girlsPrefOrder)) {
        stableMatchings.add(Arrays.copyOf(perm, num)); // 深拷贝保存
    }
} while (nextPermutation(perm));
```

使用 `do-while` 确保从初始排列 `[0,1,...,N-1]` 开始检验，`nextPermutation` 每次生成字典序下一个排列，直到枚举完所有 $N!$ 个排列。注意必须使用 `Arrays.copyOf` 深拷贝，否则所有保存的引用都指向同一数组。

### 4.3 选出 boy-optimal 稳定匹配

**第一步**：对每个男生，找出他在所有稳定匹配中能得到的最优排名：

```java
int[] boyBestRank = new int[num];
Arrays.fill(boyBestRank, Integer.MAX_VALUE);
for (int[] m : stableMatchings) {
    for (int boy = 0; boy < num; boy++) {
        int rank = boyPrefOrder[boy][m[boy]];
        if (rank < boyBestRank[boy]) {
            boyBestRank[boy] = rank;
        }
    }
}
```

**第二步**：找到让每个男生同时达到其最优排名的匹配（理论保证唯一）：

```java
for (int[] m : stableMatchings) {
    boolean isBoyOptimal = true;
    for (int boy = 0; boy < num; boy++) {
        if (boyPrefOrder[boy][m[boy]] != boyBestRank[boy]) {
            isBoyOptimal = false;
            break;
        }
    }
    if (isBoyOptimal) {
        stableMatching = m;
        break;
    }
}
```

> **理论依据（Rural Hospital Theorem）**：在所有稳定匹配中，每个男生得到的最优伴侣集合与最差伴侣集合是固定的，且存在唯一一个稳定匹配使所有男生同时达到各自最优——即 boy-optimal 稳定匹配。

---

## 5. 辅助函数

### 5.1 `isStable`：稳定性检验

```java
private static boolean isStable(int[] matching, int num,
        int[][] boyPrefOrder, int[][] girlsPrefOrder)
```

**算法逻辑**：

1. 构建反向查找表 `matchingGirl2Boy`，使得可以 $O(1)$ 查询"女生 `g` 当前配对的男生"
2. 遍历所有不在匹配中的 `(boy, girl)` 组合，检查是否构成**阻塞对（Blocking Pair）**：

$$\text{阻塞对条件} = \underbrace{boyPrefOrder[boy][girl] < boyPrefOrder[boy][currentGirl]}_{\text{boy 更偏好 girl}} \;\land\; \underbrace{girlsPrefOrder[girl][boy] < girlsPrefOrder[girl][currentBoy]}_{\text{girl 更偏好 boy}}$$

3. 若存在任何阻塞对，匹配不稳定，返回 `false`；否则返回 `true`

**时间复杂度**：$O(N^2)$

### 5.2 `nextPermutation`：字典序下一排列

```java
private static boolean nextPermutation(int[] arr)
```

标准字典序排列生成算法，四步操作：

| 步骤 | 操作 | 目的 |
|------|------|------|
| 1 | 从右往左找第一个满足 `arr[i] < arr[i+1]` 的位置 `i` | 定位需要改变的位置 |
| 2 | 从右往左找第一个满足 `arr[j] > arr[i]` 的位置 `j` | 找到比 `arr[i]` 大的最小值 |
| 3 | 交换 `arr[i]` 和 `arr[j]` | 使当前位置变大 |
| 4 | 反转 `i+1` 到末尾的部分 | 使后缀最小，确保字典序最近的下一个 |

若 `i < 0`（数组已降序排列），说明已是最大排列，返回 `false` 终止枚举。

**时间复杂度**：$O(N)$

---

## 6. 输出部分

```java
HashMap<String, String> ProcessedPair = new HashMap<>();
String[] SortedBoys = new String[num];

for (int i = 0; i < num; i++) {
    SortedBoys[i] = index2boys.get(i);
    ProcessedPair.put(index2boys.get(i), index2girls.get(stableMatching[i]));
}

Arrays.sort(SortedBoys); // 按字典序排序

for (int i = 0; i < num; i++) {
    out.println(SortedBoys[i] + " " + ProcessedPair.get(SortedBoys[i]));
}
```

将索引结果还原为名字字符串，存入 `HashMap` 后对男生名字列表按**字典序排序**输出，满足题目"按男生名字字典序输出"的要求。

---

## 7. 复杂度分析

| 模块 | 时间复杂度 | 说明 |
|------|-----------|------|
| 输入读取 | $O(N^2)$ | 读取两个 $N \times N$ 偏好矩阵 |
| 全排列枚举 | $O(N!)$ | 共 $N!$ 个排列 |
| 每次稳定性检验 | $O(N^2)$ | 检查所有非配对组合 |
| **枚举总计** | $O(N! \cdot N^2)$ | 主要瓶颈 |
| boy-optimal 筛选 | $O(S \cdot N)$ | $S$ 为稳定匹配数量，$S \ll N!$ |
| 输出排序 | $O(N \log N)$ | 对男生名字排序 |
| **总体** | $\boldsymbol{O(N! \cdot N^2)}$ | |

**适用规模**：

| $N$ | $N!$ | 估计耗时 |
|-----|------|---------|
| 5   | 120  | 极快 |
| 7   | 5,040 | 毫秒级 |
| 8   | 40,320 | 可接受 |
| 10  | 3,628,800 | 数秒 |
| 12  | 479,001,600 | 分钟级，超时 |

> 该实现仅适用于 $N \leq 8$ 的小规模测试场景，大规模问题请使用 `Gale_Shapley.java`（时间复杂度 $O(N^2)$）。

---

## 8. 与 Gale-Shapley 算法的对比

| 对比项 | `Brute_Force.java` | `Gale_Shapley.java` |
|--------|-------------------|---------------------|
| **算法思路** | 枚举所有排列，验证稳定性 | 迭代提议，直接构造稳定匹配 |
| **时间复杂度** | $O(N! \cdot N^2)$ | $O(N^2)$ |
| **空间复杂度** | $O(N! \cdot N)$（存储所有稳定匹配） | $O(N^2)$ |
| **正确性保证** | 枚举所有可能，必然找到最优解 | 算法本身保证 boy-optimal |
| **输出结果** | 与 GS 完全一致（boy-optimal） | 标准 boy-optimal 结果 |
| **适用规模** | $N \leq 8$ | $N \leq 1000$ |
| **代码复杂度** | 较高（需枚举+筛选） | 较低（逻辑直接） |
