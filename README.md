# Lecture 5 — Algorithms: Three Assignments All-in-One

> **Course**: 演算法 (Algorithms)  

---

## 📖 Overview

Three assignments implemented in a single Java file `Lecture5Algorithms.java`:

| # | Class | Algorithm | Time Complexity |
|---|-------|-----------|----------------|
| 1 | `RedBlackTree` | Red-Black Tree — Insert with Rotation & Recoloring | **O(log n)** |
| 2 | `HammingDistance` | Hamming Distance — Binary & categorical strings | **O(n)** |
| 3 | `IntegralImage` | Integral Image — 2D prefix-sum, O(1) region query | **Build O(R×C), Query O(1)** |

---

## 🚀 Compile & Run

```bash
cd src
javac -encoding UTF-8 Lecture5Algorithms.java
java -Dfile.encoding=UTF-8 Lecture5Algorithms
```

---

## Assignment 1 — Red-Black Tree

### Five Properties Enforced
| # | Property |
|---|----------|
| P1 | Every node is RED or BLACK |
| P2 | Root is always BLACK |
| P3 | All NIL leaves are BLACK (sentinel node) |
| P4 | No RED→RED (No Red-Red Violation) |
| P5 | Black-height equal on all root-to-NIL paths |

### Insertion Steps
1. **BST insert** — standard left < root < right placement
2. **Color RED** — avoids breaking black-height (P5); only risks P4
3. **Fix violations** — Recoloring and/or Rotation

### Three Fix-Up Cases
| Case | Condition | Action |
|------|-----------|--------|
| 1 | Uncle is RED | Recolor parent+uncle BLACK, grandparent RED → propagate up |
| 2 | Uncle is BLACK, inner child (LR/RL) | Rotate parent → reduce to Case 3 |
| 3 | Uncle is BLACK, outer child (LL/RR) | Rotate grandparent + recolor |

### Lecture Example: insert 10, 20, 30, 15
```
insert(10) → [10(B)]
insert(20) → [10(B) 20(R)]
insert(30) → [10(R) 20(B) 30(R)]   ← RR case: left-rotate + recolor
insert(15) → [10(B) 15(R) 20(B) 30(B)]
```

### Time Complexity
| Operation | Complexity |
|-----------|-----------|
| Insert | O(log n) — h ≤ 2log(n+1) |
| Search | O(log n) |
| Delete | O(log n) |
| Rotation | O(1) per rotation |
| Recoloring | O(log n) worst-case propagation |

---

## Assignment 2 — Hamming Distance

### Definition
Number of positions where two **equal-length** strings differ.

### Lecture Examples
| String A | String B | Distance |
|----------|----------|---------|
| `1011101` | `1001001` | **2** |
| `2143896` | `2233796` | **3** |
| `toned` | `roses` | **3** |
| `100` | `011` | **3** (red path, binary cube) |
| `010` | `111` | **2** (blue path, binary cube) |

### Time Complexity
| Operation | Complexity |
|-----------|-----------|
| `compute(a, b)` | O(n) — single scan, n = string length |
| `diffMask(a, b)` | O(n) — builds annotation string |
| Space | O(1) — counter only |

---

## Assignment 3 — Integral Image

### Definition
`ii[i][j]` = sum of all pixels in rectangle from (0,0) to (i-1,j-1).

### Build Recurrence
```
ii[i][j] = img[i-1][j-1] + ii[i-1][j] + ii[i][j-1] - ii[i-1][j-1]
```

### O(1) Region Query
For rectangle from (r1,c1) to (r2,c2) — 0-indexed inclusive:
```
sum = ii[r2+1][c2+1] - ii[r1][c2+1] - ii[r2+1][c1] + ii[r1][c1]
```

### Lecture Slide Example (5×5 image)
```
Input:          Integral Image (6×6 with zero-border):
1 2 2 4 1        0   0   0   0   0   0
3 4 1 5 2        0   1   3   5   9  10
2 3 3 2 4        0   4  10  13  22  25
4 1 5 4 6        0   6  15  21  32  39
6 3 2 1 3        0  10  20  31  46  59
                 0  16  29  42  58  74
```

### Time Complexity
| Operation | Complexity |
|-----------|-----------|
| Build | O(R × C) — fill each cell once |
| Query | **O(1)** — exactly 4 lookups + 3 arithmetic ops |
| Space | O(R × C) |
| Key insight | Naive sum per query = O(R×C); integral image = O(1) |

---

## 📚 References
- T. H. Cormen et al., *Introduction to Algorithms*, 4th ed., MIT Press, 2022
- https://brilliant.org/wiki/red-black-tree/