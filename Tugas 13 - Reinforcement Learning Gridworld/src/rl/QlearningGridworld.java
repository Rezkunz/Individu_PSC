package rl;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Tugas 13 - Pengembangan Contoh Kasus Q-Learning dari Slide Reinforcement Learning
 * pada Lingkungan Gridworld 3x4 sesuai Soal LMS:
 *
 * Tata Letak Grid 3 Baris x 4 Kolom:
 *   +------------+------------+------------+---------------+
 *   | S0  (0,0)  | S1  (0,1)  | S2  (0,2)  | S3  (0,3)     |
 *   | Putih      | Putih      | Putih      | HIJAU (GOAL)  |
 *   | R = -0.04  | R = -0.04  | R = -0.04  | R = +1.00     |
 *   +------------+------------+------------+---------------+
 *   | S4  (1,0)  | S5  (1,1)  | S6  (1,2)  | S7  (1,3)     |
 *   | Putih      | HITAM      | Putih      | MERAH (TRAP)  |
 *   | R = -0.04  | PENGHALANG | R = -0.04  | R = -1.00     |
 *   +------------+------------+------------+---------------+
 *   | S8  (2,0)  | S9  (2,1)  | S10 (2,2)  | S11 (2,3)     |
 *   | Putih      | Putih      | Putih      | Putih         |
 *   | R = -0.04  | R = -0.04  | R = -0.04  | R = -0.04     |
 *   +------------+------------+------------+---------------+
 *
 * Persamaan Update Q-Learning (sesuai Slide Perkuliahan):
 *   Q(s, a) = Q(s, a) + alpha * (R(s, a) + gamma * max_a' Q(s', a') - Q(s, a))
 */
public class QlearningGridworld {

    public static final int ROWS = 3;
    public static final int COLS = 4;
    public static final int STATES_COUNT = ROWS * COLS;

    // Jenis sel pada grid
    public static final int CELL_EMPTY = 0;
    public static final int CELL_OBSTACLE = 1; // Grid Hitam (1,1)
    public static final int CELL_TRAP = 2;     // Grid Merah (1,3)
    public static final int CELL_GOAL = 3;     // Grid Hijau (0,3)

    // Indeks aksi arah gerak agen
    public static final int ACT_UP = 0;
    public static final int ACT_DOWN = 1;
    public static final int ACT_LEFT = 2;
    public static final int ACT_RIGHT = 3;

    public static final String[] ACTION_NAMES = {"ATAS ", "BAWAH", "KIRI ", "KANAN"};
    public static final String[] ACTION_ARROWS = {"^ (ATAS)", "v (BAWAH)", "< (KIRI)", "> (KANAN)"};
    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};

    // Hyperparameter Q-Learning mengikuti kode slide (alpha = 0.1, gamma = 0.9)
    public final double alpha = 0.1;
    public final double gamma = 0.9;
    public final int episodes = 25000;

    // Reward sesuai label pada gambar soal LMS
    public static final double STEP_REWARD = -0.04;
    public static final double GOAL_REWARD = 1.00;
    public static final double TRAP_REWARD = -1.00;

    public final int[][] gridType = new int[ROWS][COLS];
    public final double[][][] Q = new double[ROWS][COLS][4];
    public final String[] stateNames = new String[STATES_COUNT];
    private final DecimalFormat df = new DecimalFormat("0.0000");

    public QlearningGridworld() {
        init();
    }

    public void init() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                gridType[r][c] = CELL_EMPTY;
                int id = toStateId(r, c);
                stateNames[id] = "S" + id + "(" + r + "," + c + ")";
            }
        }
        gridType[0][3] = CELL_GOAL;     // Grid Hijau (Goal, R = +1)
        gridType[1][1] = CELL_OBSTACLE; // Grid Hitam (Penghalang)
        gridType[1][3] = CELL_TRAP;     // Grid Merah (Jebakan, R = -1)
    }

    public static int toStateId(int r, int c) {
        return r * COLS + c;
    }

    public boolean isTerminal(int r, int c) {
        return gridType[r][c] == CELL_GOAL || gridType[r][c] == CELL_TRAP;
    }

    public boolean isValidStart(int r, int c) {
        return gridType[r][c] == CELL_EMPTY;
    }

    /**
     * Menghitung state berikutnya secara deterministik (transition probability = 1 sesuai slide).
     * Bila menabrak batas luar grid atau grid hitam (penghalang), agen tertahan di grid semula.
     */
    public int[] stepNextPos(int r, int c, int action) {
        int nr = r + DR[action];
        int nc = c + DC[action];
        if (nr < 0 || nr >= ROWS || nc < 0 || nc >= COLS || gridType[nr][nc] == CELL_OBSTACLE) {
            return new int[]{r, c};
        }
        return new int[]{nr, nc};
    }

    public double rewardAt(int nr, int nc) {
        if (gridType[nr][nc] == CELL_GOAL) {
            return GOAL_REWARD;
        }
        if (gridType[nr][nc] == CELL_TRAP) {
            return TRAP_REWARD;
        }
        return STEP_REWARD;
    }

    /**
     * Proses pelatihan Q-Learning mengembangkan method run() pada slide perkuliahan.
     */
    public void run() {
        Random rand = new Random(42);
        List<int[]> startCells = getValidStartCells();

        for (int ep = 0; ep < episodes; ep++) {
            int[] start = startCells.get(rand.nextInt(startCells.size()));
            int r = start[0];
            int c = start[1];

            int safetySteps = 0;
            while (!isTerminal(r, c) && safetySteps < 200) {
                // Pemilihan aksi eksplorasi acak selama pelatihan (sesuai slide)
                int action = rand.nextInt(4);
                int[] next = stepNextPos(r, c, action);
                int nr = next[0];
                int nc = next[1];

                double reward = rewardAt(nr, nc);
                double maxNextQ = isTerminal(nr, nc) ? 0.0 : maxQ(nr, nc);

                double currentQ = Q[r][c][action];
                double updatedQ = currentQ + alpha * (reward + gamma * maxNextQ - currentQ);
                Q[r][c][action] = updatedQ;

                r = nr;
                c = nc;
                safetySteps++;
            }
        }
    }

    public double maxQ(int r, int c) {
        if (isTerminal(r, c) || gridType[r][c] == CELL_OBSTACLE) {
            return 0.0;
        }
        double maxVal = Double.NEGATIVE_INFINITY;
        for (int a = 0; a < 4; a++) {
            if (Q[r][c][a] > maxVal) {
                maxVal = Q[r][c][a];
            }
        }
        return maxVal;
    }

    /**
     * Mengembalikan aksi optimal pi*(s) = argmax_a Q*(s, a) pada grid (r, c).
     */
    public int policy(int r, int c) {
        int bestAction = 0;
        double maxVal = Double.NEGATIVE_INFINITY;
        for (int a = 0; a < 4; a++) {
            if (Q[r][c][a] > maxVal) {
                maxVal = Q[r][c][a];
                bestAction = a;
            }
        }
        return bestAction;
    }

    public List<int[]> getValidStartCells() {
        List<int[]> list = new ArrayList<>();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (isValidStart(r, c)) {
                    list.add(new int[]{r, c});
                }
            }
        }
        return list;
    }

    public void printResult() {
        System.out.println("\n[1] TABEL NILAI Q*(s, a) HASIL PELATIHAN (" + episodes + " EPISODE):");
        System.out.println("    +-------------+-----------+-----------+-----------+-----------+-----------+");
        System.out.println("    | Grid State  |   ATAS    |   BAWAH   |   KIRI    |   KANAN   |  V*(s)    |");
        System.out.println("    +-------------+-----------+-----------+-----------+-----------+-----------+");
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                String name = stateNames[toStateId(r, c)];
                if (gridType[r][c] == CELL_OBSTACLE) {
                    System.out.printf("    | %-11s |        [GRID HITAM - PENGHALANG / OBSTACLE]           |%n", name);
                } else if (gridType[r][c] == CELL_GOAL) {
                    System.out.printf("    | %-11s |        [GRID HIJAU - TERMINAL GOAL (R = +1.00)]       |%n", name);
                } else if (gridType[r][c] == CELL_TRAP) {
                    System.out.printf("    | %-11s |        [GRID MERAH - TERMINAL JEBAKAN (R = -1.00)]    |%n", name);
                } else {
                    System.out.printf("    | %-11s | %9s | %9s | %9s | %9s | %9s |%n",
                            name,
                            df.format(Q[r][c][ACT_UP]),
                            df.format(Q[r][c][ACT_DOWN]),
                            df.format(Q[r][c][ACT_LEFT]),
                            df.format(Q[r][c][ACT_RIGHT]),
                            df.format(maxQ(r, c)));
                }
            }
        }
        System.out.println("    +-------------+-----------+-----------+-----------+-----------+-----------+");
    }

    public void showPolicy() {
        System.out.println("\n[2] OPTIMAL POLICY pi*(s) (Format Transisi Slide & Peta Grid 3x4):");
        for (int[] cell : getValidStartCells()) {
            int r = cell[0];
            int c = cell[1];
            int bestAct = policy(r, c);
            int[] next = stepNextPos(r, c, bestAct);
            String fromName = stateNames[toStateId(r, c)];
            String toName = stateNames[toStateId(next[0], next[1])];
            System.out.printf("    from %-10s --[%s]--> goto %-10s (Q* = %s)%n",
                    fromName, ACTION_ARROWS[bestAct], toName, df.format(Q[r][c][bestAct]));
        }

        System.out.println("\n    Visualisasi Peta Optimal Policy Gridworld 3x4:");
        String border = "    +-------------------+-------------------+-------------------+-------------------+";
        System.out.println(border);
        for (int r = 0; r < ROWS; r++) {
            StringBuilder line1 = new StringBuilder("    |");
            StringBuilder line2 = new StringBuilder("    |");
            for (int c = 0; c < COLS; c++) {
                String idStr = stateNames[toStateId(r, c)];
                String label;
                if (gridType[r][c] == CELL_GOAL) {
                    label = "[HIJAU: GOAL +1]";
                } else if (gridType[r][c] == CELL_TRAP) {
                    label = "[MERAH: TRAP -1]";
                } else if (gridType[r][c] == CELL_OBSTACLE) {
                    label = "[HITAM: TEMBOK]";
                } else {
                    label = "Policy: " + ACTION_ARROWS[policy(r, c)];
                }
                line1.append(String.format(" %-17s |", idStr));
                line2.append(String.format(" %-17s |", label));
            }
            System.out.println(line1);
            System.out.println(line2);
            System.out.println(border);
        }
    }

    /**
     * Simulasi lintasan optimal ketika agen diterjunkan di SETIAP grid putih yang tersedia.
     */
    public void simulateAllDropLocations() {
        System.out.println("\n[3] SIMULASI LINTASAN OPTIMAL DARI SETIAP GRID TEMPAT AGEN DITERJUNKAN:");
        for (int[] start : getValidStartCells()) {
            int r = start[0];
            int c = start[1];
            double totalReward = 0.0;
            int steps = 0;
            StringBuilder path = new StringBuilder(stateNames[toStateId(r, c)]);

            while (!isTerminal(r, c) && steps < 30) {
                int a = policy(r, c);
                int[] next = stepNextPos(r, c, a);
                double rew = rewardAt(next[0], next[1]);
                totalReward += rew;
                steps++;
                path.append(" -[").append(ACTION_NAMES[a].trim()).append("]-> ")
                    .append(stateNames[toStateId(next[0], next[1])]);
                r = next[0];
                c = next[1];
            }
            String endStatus = gridType[r][c] == CELL_GOAL ? "GOAL (+1)" : "TRAP (-1)";
            System.out.printf("    * Start %-9s (%d langkah, Total Reward = %+6.2f, Akhir = %s):%n      %s%n",
                    stateNames[toStateId(start[0], start[1])], steps, totalReward, endStatus, path);
        }
    }

    public static void main(String[] args) throws Exception {
        long begin = System.currentTimeMillis();
        System.out.println("======================================================================================");
        System.out.println("  TUGAS 13 - REINFORCEMENT LEARNING (Q-LEARNING OPTIMAL POLICY GRIDWORLD 3x4)");
        System.out.println("======================================================================================");

        QlearningGridworld rl = new QlearningGridworld();
        rl.run();
        rl.printResult();
        rl.showPolicy();
        rl.simulateAllDropLocations();

        String pngPath = "output/gridworld_optimal_policy.png";
        GridworldPolicyVisualizer.saveVisualization(rl, pngPath);

        long end = System.currentTimeMillis();
        System.out.println("\n[Output Visual] Peta Optimal Policy & Q-Values disimpan ke: " + pngPath);
        System.out.printf("Waktu Eksekusi: %.3f detik.%n", (end - begin) / 1000.0);
    }
}
