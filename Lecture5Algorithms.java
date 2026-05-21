/**
 * Lecture5Algorithms.java
 *
 * Assignment 1: Red-Black Tree   — Insert with Rotation & Recoloring, O(log n)
 * Assignment 2: Hamming Distance — Binary & categorical strings,       O(n)
 * Assignment 3: Integral Image   — 2D prefix-sum table, O(1) query

 */
public class Lecture5Algorithms {
    public static void main(String[] args) {
        banner("Assignment 1 — Red-Black Tree", "Insert, Rotate, Recolor | O(log n)");
        RedBlackTree rbt = new RedBlackTree();
        // Lecture slide example: insert 10, 20, 30, 15
        int[] values = {10, 20, 30, 15};
        for (int v : values) {
            rbt.insert(v);
            System.out.println("  insert(" + v + ")  →  " + rbt.treeString());
        }
        rbt.printComplexity();

        banner("Assignment 2 — Hamming Distance", "Binary & Categorical | O(n)");
        HammingDistance hd = new HammingDistance();
        hd.demo();
        hd.printComplexity();

        banner("Assignment 3 — Integral Image", "2D Prefix-Sum | Build O(r*c), Query O(1)");
        int[][] img = {
            {1, 2, 2, 4, 1},
            {3, 4, 1, 5, 2},
            {2, 3, 3, 2, 4},
            {4, 1, 5, 4, 6},
            {6, 3, 2, 1, 3}
        };
        IntegralImage ii = new IntegralImage(img);
        ii.printInput();
        ii.printIntegral();
        ii.queryDemo();
        ii.printComplexity();
    }

    static void banner(String title, String sub) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.printf( "║  %-52s║%n", title);
        System.out.printf( "║  %-52s║%n", sub);
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }
}


// ═══════════════════════════════════════════════════════════════════
// ASSIGNMENT 1 — Red-Black Tree
//
// Five RB-Tree properties enforced:
//   P1. Every node is RED or BLACK.
//   P2. Root is BLACK.
//   P3. All NIL leaves are BLACK (sentinel node).
//   P4. No RED→RED (No Red-Red Violation).
//   P5. Black-height is equal on all root-to-NIL paths.
//
// Insertion algorithm:
//   Step 1: Standard BST insert (left < root < right).
//   Step 2: Color new node RED (avoids breaking black-height, P5).
//   Step 3: Fix violations with Recoloring and/or Rotation.
//
// Time Complexity:
//   Insert : O(log n)  — tree height h ≤ 2log(n+1)
//   Search : O(log n)
//   Delete : O(log n)
//   Space  : O(n)
// ═══════════════════════════════════════════════════════════════════
class RedBlackTree {
    static final boolean RED   = true;
    static final boolean BLACK = false;

    // ── Node class ─────────────────────────────────────────────────
    class Node {
        int     key;
        boolean color;
        Node    left, right, parent;

        Node(int key) {
            this.key    = key;
            this.color  = RED;       // Step 2: new node is always RED
            this.left   = NIL;
            this.right  = NIL;
            this.parent = NIL;
        }
    }

    // Sentinel NIL node (represents all black leaves — Property P3)
    private final Node NIL;
    private Node root;

    public RedBlackTree() {
        NIL       = new Node(0);
        NIL.color = BLACK;
        root      = NIL;
    }

    // ── Public insert ───────────────────────────────────────────────
    /**
     * Step 1: Standard BST insert.
     * Step 2: Color RED (done in Node constructor).
     * Step 3: Fix RB violations.
     * Time: O(log n)
     */
    public void insert(int key) {
        Node z = new Node(key);

        // BST insert: find correct position
        Node y = NIL, x = root;
        while (x != NIL) {
            y = x;
            x = (z.key < x.key) ? x.left : x.right;
        }
        z.parent = y;
        if (y == NIL)           root       = z;
        else if (z.key < y.key) y.left     = z;
        else                    y.right    = z;

        // Fix Red-Red violations
        insertFixup(z);
    }

    // ── Fix-up after insert ─────────────────────────────────────────
    /**
     * Repair RB-Tree properties after inserting node z (RED).
     * Three cases depending on uncle's color:
     *   Case 1: Uncle is RED  → Recolor parent, uncle BLACK; grandparent RED → propagate up.
     *   Case 2: Uncle is BLACK, z is inner child (LR or RL) → Rotate to reduce to Case 3.
     *   Case 3: Uncle is BLACK, z is outer child (LL or RR) → Rotate grandparent + recolor.
     */
    private void insertFixup(Node z) {
        while (z.parent.color == RED) {               // P4 violated: RED→RED
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;

                if (uncle.color == RED) {
                    // Case 1: uncle RED → Recolor, move z up
                    z.parent.color         = BLACK;
                    uncle.color            = BLACK;
                    z.parent.parent.color  = RED;
                    z = z.parent.parent;

                } else {
                    if (z == z.parent.right) {
                        // Case 2: LR → left-rotate parent → reduce to Case 3
                        z = z.parent;
                        rotateLeft(z);
                    }
                    // Case 3: LL → right-rotate grandparent + recolor
                    z.parent.color        = BLACK;
                    z.parent.parent.color = RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                // Mirror: right subtree
                Node uncle = z.parent.parent.left;

                if (uncle.color == RED) {
                    // Case 1 (mirror)
                    z.parent.color        = BLACK;
                    uncle.color           = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;

                } else {
                    if (z == z.parent.left) {
                        // Case 2 (mirror): RL → right-rotate parent
                        z = z.parent;
                        rotateRight(z);
                    }
                    // Case 3 (mirror): RR → left-rotate grandparent
                    z.parent.color        = BLACK;
                    z.parent.parent.color = RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.color = BLACK;   // P2: root always BLACK
    }

    // ── Rotations ───────────────────────────────────────────────────
    /**
     * Left Rotation around node x.
     * Used for RR and LR imbalance cases.
     *        x                  y
     *       / \                / \
     *      A   y     →        x   C
     *         / \            / \
     *        B   C          A   B
     */
    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != NIL) y.left.parent = x;
        y.parent = x.parent;
        if      (x.parent == NIL)          root          = y;
        else if (x == x.parent.left)       x.parent.left = y;
        else                               x.parent.right = y;
        y.left   = x;
        x.parent = y;
    }

    /**
     * Right Rotation around node x.
     * Used for LL and RL imbalance cases.
     *        x                y
     *       / \              / \
     *      y   C    →       A   x
     *     / \                  / \
     *    A   B                B   C
     */
    private void rotateRight(Node x) {
        Node y  = x.left;
        x.left  = y.right;
        if (y.right != NIL) y.right.parent = x;
        y.parent = x.parent;
        if      (x.parent == NIL)          root           = y;
        else if (x == x.parent.right)      x.parent.right = y;
        else                               x.parent.left  = y;
        y.right  = x;
        x.parent = y;
    }

    // ── Search ──────────────────────────────────────────────────────
    /** BST search. Time: O(log n) */
    public boolean search(int key) {
        Node x = root;
        while (x != NIL) {
            if      (key == x.key) return true;
            else if (key  < x.key) x = x.left;
            else                   x = x.right;
        }
        return false;
    }

    // ── Display helpers ─────────────────────────────────────────────
    /** Returns an in-order string showing key(color) for each node */
    public String treeString() {
        StringBuilder sb = new StringBuilder();
        inorder(root, sb);
        return "[" + sb.toString().trim() + "]";
    }

    private void inorder(Node n, StringBuilder sb) {
        if (n == NIL) return;
        inorder(n.left, sb);
        sb.append(n.key).append(n.color == RED ? "(R)" : "(B)").append(" ");
        inorder(n.right, sb);
    }

    /** Visual level-order display */
    public void printTree() {
        if (root == NIL) { System.out.println("  (empty)"); return; }
        java.util.Queue<Node> q = new java.util.LinkedList<>();
        q.offer(root);
        System.out.println("  Level-order:");
        while (!q.isEmpty()) {
            int sz = q.size();
            System.out.print("    ");
            for (int i = 0; i < sz; i++) {
                Node n = q.poll();
                System.out.printf("%d(%s) ", n.key, n.color==RED?"R":"B");
                if (n.left  != NIL) q.offer(n.left);
                if (n.right != NIL) q.offer(n.right);
            }
            System.out.println();
        }
    }

    public void printComplexity() {
        System.out.println();
        System.out.println("  Time Complexity (Red-Black Tree):");
        System.out.println("  ┌──────────────┬─────────────────────────────────────┐");
        System.out.println("  │ Operation    │ Complexity                          │");
        System.out.println("  ├──────────────┼─────────────────────────────────────┤");
        System.out.println("  │ Insert       │ O(log n) — height h ≤ 2log(n+1)    │");
        System.out.println("  │ Search       │ O(log n)                            │");
        System.out.println("  │ Delete       │ O(log n)                            │");
        System.out.println("  │ Rotation     │ O(1)  per rotation                  │");
        System.out.println("  │ Recoloring   │ O(log n) worst case propagation     │");
        System.out.println("  │ Space        │ O(n)                                │");
        System.out.println("  └──────────────┴─────────────────────────────────────┘");
        System.out.println("  Guarantee: max path ≤ 2 * min path  (Red-Red rule)");
        System.out.println("  Final tree after {10,20,30,15}:");
        printTree();
    }
}


// ═══════════════════════════════════════════════════════════════════
// ASSIGNMENT 2 — Hamming Distance
//
// Definition: Number of positions where two strings of equal length differ.
// Applies to:
//   - Binary strings  : 1011101 vs 1001001 → distance = 2
//   - Integer strings : 2143896 vs 2233796 → distance = 3
//   - Categorical     : "toned"  vs "roses" → distance = 3
//
// Time Complexity:
//   compute(a, b) : O(n)  — single linear scan, n = string length
//   Space         : O(1)  — only a counter
// ═══════════════════════════════════════════════════════════════════
class HammingDistance {

    /**
     * Compute Hamming distance between two equal-length strings.
     * Time:  O(n) — compare each character once
     * Space: O(1) — only a counter variable
     *
     * @throws IllegalArgumentException if lengths differ
     */
    public int compute(String a, String b) {
        if (a.length() != b.length())
            throw new IllegalArgumentException(
                "Hamming distance requires equal-length strings: "
                + "\"" + a + "\" (len=" + a.length() + ") vs "
                + "\"" + b + "\" (len=" + b.length() + ")");
        int dist = 0;
        for (int i = 0; i < a.length(); i++)
            if (a.charAt(i) != b.charAt(i)) dist++;
        return dist;
    }

    /**
     * Returns a diff string highlighting mismatched positions with '^'.
     * Space: O(n)
     */
    public String diffMask(String a, String b) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < a.length(); i++)
            sb.append(a.charAt(i) != b.charAt(i) ? '^' : ' ');
        return sb.toString();
    }

    public void demo() {
        String[][] pairs = {
            {"1011101", "1001001"},   // binary   → distance 2
            {"2143896", "2233796"},   // integer  → distance 3
            {"toned",   "roses" },    // category → distance 3
        };
        System.out.println("  Pair comparisons from lecture slide:");
        for (String[] p : pairs) {
            int d = compute(p[0], p[1]);
            System.out.printf("  A: %s%n", p[0]);
            System.out.printf("  B: %s%n", p[1]);
            System.out.printf("     %s%n", diffMask(p[0], p[1]));
            System.out.printf("  Hamming Distance = %d  (n=%d, O(n))%n%n", d, p[0].length());
        }

        // Additional: binary cube demo
        System.out.println("  3-bit binary cube paths (from slide):");
        System.out.println("  100 → 011 : distance = " + compute("100","011") + "  (red path)");
        System.out.println("  010 → 111 : distance = " + compute("010","111") + "  (blue path)");
    }

    public void printComplexity() {
        System.out.println();
        System.out.println("  Time Complexity (Hamming Distance):");
        System.out.println("  ┌──────────────┬─────────────────────────────────────┐");
        System.out.println("  │ Operation    │ Complexity                          │");
        System.out.println("  ├──────────────┼─────────────────────────────────────┤");
        System.out.println("  │ compute(a,b) │ O(n)  — n = string length           │");
        System.out.println("  │ diffMask     │ O(n)  — builds diff annotation      │");
        System.out.println("  │ Space        │ O(1)  — counter only                │");
        System.out.println("  └──────────────┴─────────────────────────────────────┘");
        System.out.println("  Best/Worst/Average: all O(n)  (always scans all n chars)");
    }
}


// ═══════════════════════════════════════════════════════════════════
// ASSIGNMENT 3 — Integral Image (Summed Area Table)
//
// Integral image ii[i][j] = sum of all pixels in the rectangle
// from (0,0) to (i-1, j-1) of the input image.
//
// Build recurrence (1-indexed, with zero-padding border):
//   ii[i][j] = img[i-1][j-1] + ii[i-1][j] + ii[i][j-1] - ii[i-1][j-1]
//
// Region sum query for rectangle (r1,c1) to (r2,c2) (0-indexed):
//   sum = ii[r2+1][c2+1] - ii[r1][c2+1] - ii[r2+1][c1] + ii[r1][c1]
//
// Time Complexity:
//   Build  : O(R * C)  — fill each cell once
//   Query  : O(1)      — 4 lookups + 3 arithmetic ops, regardless of region size
//   Space  : O(R * C)
// ═══════════════════════════════════════════════════════════════════
class IntegralImage {
    private final int[][] img;
    private final int[][] ii;     // integral image (R+1) x (C+1) with zero-padding
    private final int R, C;

    /**
     * Builds the integral image from input img.
     * Time: O(R * C)
     */
    public IntegralImage(int[][] img) {
        this.img = img;
        this.R   = img.length;
        this.C   = img[0].length;
        this.ii  = new int[R + 1][C + 1];    // zero-padded border

        // Phase 1: row-wise prefix sums
        // Phase 2: column-wise prefix sums
        // (combined in one pass)
        for (int i = 1; i <= R; i++)
            for (int j = 1; j <= C; j++)
                ii[i][j] = img[i-1][j-1]
                          + ii[i-1][j]       // above
                          + ii[i][j-1]       // left
                          - ii[i-1][j-1];    // subtract double-counted corner
    }

    /**
     * Query the sum of all pixels in rectangle (r1,c1)→(r2,c2), 0-indexed inclusive.
     * Time: O(1) — exactly 4 table lookups + 3 arithmetic operations.
     */
    public int query(int r1, int c1, int r2, int c2) {
        return ii[r2+1][c2+1]
             - ii[r1  ][c2+1]
             - ii[r2+1][c1  ]
             + ii[r1  ][c1  ];
    }

    public void printInput() {
        System.out.println("  Input image (" + R + "x" + C + "):");
        for (int[] row : img) {
            System.out.print("    ");
            for (int v : row) System.out.printf("%3d", v);
            System.out.println();
        }
    }

    public void printIntegral() {
        System.out.println("  Integral image (" + (R+1) + "x" + (C+1) + " with zero-border):");
        for (int[] row : ii) {
            System.out.print("    ");
            for (int v : row) System.out.printf("%5d", v);
            System.out.println();
        }
    }

    public void queryDemo() {
        System.out.println("  Region sum queries (O(1) each):");

        // Full image sum
        int full = query(0, 0, R-1, C-1);
        System.out.printf("  query(0,0 → %d,%d) = %d  [full image]%n", R-1, C-1, full);

        // 3x3 top-left subregion
        int tl = query(0, 0, 2, 2);
        System.out.printf("  query(0,0 → 2,2)   = %d  [top-left 3x3]%n", tl);

        // Single pixel (2,3)
        int sp = query(2, 3, 2, 3);
        System.out.printf("  query(2,3 → 2,3)   = %d  [single pixel img[2][3]=%d]%n", sp, img[2][3]);

        // Region from lecture slide: rows 1-3, cols 1-3 (0-indexed)
        int mid = query(1, 1, 3, 3);
        System.out.printf("  query(1,1 → 3,3)   = %d  [inner 3x3 region]%n", mid);
    }

    public void printComplexity() {
        System.out.println();
        System.out.println("  Time Complexity (Integral Image):");
        System.out.println("  ┌──────────────┬─────────────────────────────────────┐");
        System.out.println("  │ Operation    │ Complexity                          │");
        System.out.println("  ├──────────────┼─────────────────────────────────────┤");
        System.out.println("  │ Build        │ O(R * C)  — fill (R+1)x(C+1) table │");
        System.out.println("  │ Query        │ O(1)      — 4 lookups, 3 ops        │");
        System.out.println("  │ Space        │ O(R * C)  — integral table          │");
        System.out.println("  └──────────────┴─────────────────────────────────────┘");
        System.out.println("  Key insight: precompute once O(R*C), then any rectangle");
        System.out.println("               sum in O(1) vs naive O(R*C) per query.");
        System.out.printf( "  This image: Build O(%d*%d)=O(%d), every query O(1)%n",R,C,R*C);
    }
}
