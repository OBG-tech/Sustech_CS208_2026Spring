# CS208 Lab Assignment 2: 基于 Huffman 编码的文件压缩与解压

## 项目概述

本项目实现了一个完整的基于 Huffman 编码的文件压缩与解压系统，支持所有二进制/文本文件类型。项目包含独立的压缩器（Compressor）和解压器（Decompressor），以及自动化验证脚本。

## 项目结构

```
Assignment2/
├── src/
│   ├── Compressor.java      # 压缩器源代码
│   └── Decompressor.java    # 解压器源代码
├── bin/
│   ├── compressor/          # 压缩器编译输出
│   └── decompressor/        # 解压器编译输出
├── testcases/               # 测试用例
│   ├── empty.txt            # 空文件
│   ├── small.txt            # 小文本文件
│   ├── large.txt            # 大文本文件
│   ├── binary.bin           # 二进制文件
│   ├── random.bin           # 随机数据文件
│   └── sustech.jpeg         # 图片文件
├── output/                  # 压缩/解压输出目录
├── run_verify.sh            # 自动化验证脚本
└── README.md                # 本文档
```

## 压缩文件格式设计

压缩后的文件（`.huff`）由 **文件头（Header）** 和 **编码数据（Encoded Data）** 两部分组成。

### 文件头结构

| 偏移量 | 字段名 | 数据类型 | 字节数 | 说明 |
|--------|--------|----------|--------|------|
| 0 | Magic Number | `byte[4]` | 4 | 文件签名，固定为 `H` `U` `F` `2` (0x48 0x55 0x46 0x32) |
| 4 | Original Size | `int` (大端序) | 4 | 原始文件大小（字节数），用于解压时截断多余数据 |
| 8 | Padding Bits | `byte` | 1 | 编码数据末尾的填充位数（0~7），用于去除填充位 |
| 9 | Tree Bit Length | `int` (大端序) | 4 | Huffman 树的序列化比特长度 |
| 13 | Tree Data | `byte[]` | 可变 | 序列化后的 Huffman 树比特数据 |
| 13+N | Encoded Data | `byte[]` | 可变 | 压缩后的比特流数据 |

### Huffman 树序列化规则

采用 **前序遍历** 递归序列化，每个节点按以下规则写入：

- **叶子节点**：写入 `1`（1 比特）+ 该字节的原始值（8 比特），共 9 比特
- **内部节点**：写入 `0`（1 比特），然后递归序列化左子树和右子树
- **空树**（输入文件为空）：不写入任何树数据，`Tree Bit Length = 0`
- **单字节文件**：仅包含一个叶子节点，编码时所有数据使用 `"0"` 编码

解码时按相同的前序遍历规则反序列化重建树结构。

### 填充位处理

编码数据按比特写入，最后一个字节可能不满 8 位时：
- 将剩余位**左移并用 0 填充**至高 8 位，凑成一个完整字节
- 填充位数（0~7）记录在文件头 `Padding Bits` 字段中
- 解压时，通过 `编码数据字节数 × 8 - 填充位数` 得到有效的编码比特长度，忽略末尾填充位

## 编译与运行

### 环境要求

- JDK 8 或更高版本
- Bash（用于运行验证脚本）

### 编译

```bash
# 编译压缩器
javac -d bin/compressor src/Compressor.java

# 编译解压器
javac -d bin/decompressor src/Decompressor.java
```

### 压缩文件

```bash
# 命令行参数方式（输入文件路径，输出文件路径可选）
java -cp bin/compressor Compressor testcases/small.txt output/small.txt.huff

# 省略输出路径时，默认输出到 output/<文件名>.huff
java -cp bin/compressor Compressor testcases/small.txt

# 交互式输入（从标准输入读取文件路径）
java -cp bin/compressor Compressor
```

### 解压文件

```bash
# 命令行参数方式
java -cp bin/decompressor Decompressor output/small.txt.huff output/decoded_small.txt

# 省略输出路径时，默认输出到 output/decoded_<文件名>
java -cp bin/decompressor Decompressor output/small.txt.huff

# 交互式输入
java -cp bin/decompressor Decompressor
```

### 自动化验证脚本

```bash
# 完整流程：清理 → 编译 → 压缩 → 解压 → 验证
./run_verify.sh

# 或分步执行
./run_verify.sh clean       # 清理 bin/ 和 output/
./run_verify.sh make        # 仅编译
./run_verify.sh compress    # 仅压缩 testcases/ 中所有文件
./run_verify.sh decompress  # 仅解压 output/ 中所有 .huff 文件
./run_verify.sh verify      # 仅对原始文件和解压文件进行逐字节比对
```

脚本输出示例：
```
===== Step 1: Clean =====
Clean finished
===== Step 2: Compile =====
Compile finished
===== Step 3: Compress =====
Compressing testcases/binary.bin
Compressing testcases/empty.txt
Compressing testcases/large.txt
Compressing testcases/random.bin
Compressing testcases/small.txt
Compressing testcases/sustech.jpeg
===== Step 4: Decompress =====
Decompressing output/binary.bin.huff to output/decoded_binary.bin
...
===== Step 5: Verification =====
[Pass] binary.bin vs decoded_binary.bin
[Pass] empty.txt vs decoded_empty.txt
[Pass] large.txt vs decoded_large.txt
[Pass] random.bin vs decoded_random.bin
[Pass] small.txt vs decoded_small.txt
[Pass] sustech.jpeg vs decoded_sustech.jpeg
===== DONE =====
```

## 测试结果

所有 6 个测试用例均通过逐字节比对验证。

| 测试文件 | 原始大小 | 压缩后大小 | 压缩率 | 说明 |
|----------|----------|------------|--------|------|
| empty.txt | 0 B | 13 B | N/A | 仅保留文件头 |
| small.txt | 46 B | 62 B | 134.78% | 小文件 + 文件头开销导致体积增大 |
| large.txt | 3.13 MB | 1.11 MB | 36.32% | 文本文件压缩效果显著 |
| binary.bin | 1 KB | 1.30 KB | 130.17% | 小文件 + 数据分布均匀 |
| random.bin | 5.72 MB | 5.72 MB | ~100% | 随机数据各字节频率相近，几乎无法压缩 |
| sustech.jpeg | 34.3 KB | 34.6 KB | 100.91% | JPEG 本身已高度压缩 |

## 关键设计说明

### 边界情况处理

1. **空文件**：不构建 Huffman 树（`root = null`），解压时直接返回空字节数组
2. **单字节文件**：Huffman 树仅有一个叶子节点，编码使用 `"0"`，解压时用该字节值填充整个输出

### 为什么二进制/随机文件压缩效果差

Huffman 编码的核心原理是利用字符出现频率的差异，给高频字节分配短编码、低频字节分配长编码。对于文本文件，字节频率分布极不均匀（空格、字母 e/t/a 等出现频率远高于其他字符），因此压缩效果显著。而对于：
- **随机数据**：所有 256 种字节值出现频率接近均匀分布，Huffman 编码无法产生比原始数据更短的编码
- **已压缩格式**（如 JPEG、ZIP）：文件本身已经过压缩算法优化，字节频率趋于均匀，二次压缩无效果，甚至会因文件头开销而体积增大
