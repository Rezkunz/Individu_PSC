package rl;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Generator visualisasi PNG Gridworld 3x4 menggunakan Java2D:
 * - Panel Kiri : Peta Optimal Policy pi*(s) di setiap grid beserta panah arah, nilai V*(s),
 *                Grid Hijau (Goal +1), Grid Merah (Jebakan -1), dan Grid Hitam (Penghalang).
 * - Panel Kanan: Rincian nilai Q*(s, a) keempat arah (Atas, Bawah, Kiri, Kanan) di setiap sel.
 */
public class GridworldPolicyVisualizer {

    public static void saveVisualization(QlearningGridworld rl, String outputPath) throws IOException {
        int width = 1320;
        int height = 560;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(new Color(248, 250, 252));
        g.fillRect(0, 0, width, height);

        g.setColor(new Color(15, 23, 42));
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        g.drawString("Tugas 13 - Q-Learning Gridworld 3x4: Optimal Policy di Setiap Grid & Nilai Q*(s, a)", 34, 36);

        int cellW = 140;
        int cellH = 125;

        // Panel Kiri: Optimal Policy Grid
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.setColor(new Color(30, 41, 59));
        g.drawString("A. Peta Optimal Policy pi*(s) & State Value V*(s)", 40, 74);
        drawPolicyGrid(g, rl, 40, 92, cellW, cellH);

        // Panel Kanan: 4-Triangle Q-Values Grid
        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.setColor(new Color(30, 41, 59));
        g.drawString("B. Rincian Q*(s, a) Empat Arah di Setiap Grid", 710, 74);
        drawQTriangleGrid(g, rl, 710, 92, cellW, cellH);

        // Catatan parameter di bagian bawah
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(new Color(71, 85, 105));
        g.drawString(String.format(
                "Parameter Q-Learning: alpha = %.2f | gamma = %.2f | Step Reward = %.2f | Hijau (Goal) = +1.00 | Merah (Jebakan) = -1.00 | Hitam = Penghalang",
                rl.alpha, rl.gamma, QlearningGridworld.STEP_REWARD), 40, 515);

        g.dispose();
        File outFile = new File(outputPath);
        if (outFile.getParentFile() != null && !outFile.getParentFile().exists()) {
            outFile.getParentFile().mkdirs();
        }
        ImageIO.write(img, "png", outFile);
    }

    private static void drawPolicyGrid(Graphics2D g, QlearningGridworld rl, int startX, int startY, int cw, int ch) {
        for (int r = 0; r < QlearningGridworld.ROWS; r++) {
            for (int c = 0; c < QlearningGridworld.COLS; c++) {
                int x = startX + c * cw;
                int y = startY + r * ch;
                int type = rl.gridType[r][c];
                String stateLbl = "S" + QlearningGridworld.toStateId(r, c) + " (" + r + "," + c + ")";

                if (type == QlearningGridworld.CELL_OBSTACLE) {
                    g.setColor(new Color(15, 23, 42));
                    g.fillRect(x, y, cw, ch);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("SansSerif", Font.BOLD, 12));
                    drawCentered(g, "PENGHALANG", x + cw / 2, y + ch / 2 + 4);
                } else if (type == QlearningGridworld.CELL_GOAL) {
                    g.setColor(new Color(22, 163, 74));
                    g.fillRect(x, y, cw, ch);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("SansSerif", Font.BOLD, 15));
                    drawCentered(g, "GOAL", x + cw / 2, y + ch / 2 - 6);
                    g.setFont(new Font("SansSerif", Font.BOLD, 13));
                    drawCentered(g, "R = +1.00", x + cw / 2, y + ch / 2 + 16);
                } else if (type == QlearningGridworld.CELL_TRAP) {
                    g.setColor(new Color(220, 38, 38));
                    g.fillRect(x, y, cw, ch);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("SansSerif", Font.BOLD, 15));
                    drawCentered(g, "JEBAKAN", x + cw / 2, y + ch / 2 - 6);
                    g.setFont(new Font("SansSerif", Font.BOLD, 13));
                    drawCentered(g, "R = -1.00", x + cw / 2, y + ch / 2 + 16);
                } else {
                    double v = rl.maxQ(r, c);
                    // Gradasi biru lembut berdasarkan kedekatan nilai V*(s) ke Goal
                    int tint = Math.max(215, Math.min(250, 250 - (int) (v * 35)));
                    g.setColor(new Color(tint, tint + 3 > 255 ? 255 : tint + 3, 255));
                    g.fillRect(x, y, cw, ch);

                    int bestAct = rl.policy(r, c);
                    drawArrow(g, x + cw / 2, y + ch / 2 - 4, bestAct, new Color(29, 78, 216));

                    g.setColor(new Color(30, 41, 59));
                    g.setFont(new Font("SansSerif", Font.BOLD, 11));
                    drawCentered(g, QlearningGridworld.ACTION_NAMES[bestAct].trim(), x + cw / 2, y + ch - 26);
                    g.setFont(new Font("SansSerif", Font.PLAIN, 11));
                    drawCentered(g, String.format("V* = %.3f", v), x + cw / 2, y + ch - 10);
                }

                // Label koordinat di sudut kiri atas sel
                g.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g.setColor(type == QlearningGridworld.CELL_EMPTY ? new Color(100, 116, 139) : new Color(226, 232, 240));
                g.drawString(stateLbl, x + 6, y + 15);

                g.setColor(new Color(51, 65, 85));
                g.setStroke(new BasicStroke(1.8f));
                g.drawRect(x, y, cw, ch);
            }
        }
    }

    private static void drawQTriangleGrid(Graphics2D g, QlearningGridworld rl, int startX, int startY, int cw, int ch) {
        for (int r = 0; r < QlearningGridworld.ROWS; r++) {
            for (int c = 0; c < QlearningGridworld.COLS; c++) {
                int x = startX + c * cw;
                int y = startY + r * ch;
                int type = rl.gridType[r][c];

                if (type == QlearningGridworld.CELL_OBSTACLE) {
                    g.setColor(new Color(15, 23, 42));
                    g.fillRect(x, y, cw, ch);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("SansSerif", Font.BOLD, 12));
                    drawCentered(g, "OBSTACLE", x + cw / 2, y + ch / 2 + 4);
                } else if (type == QlearningGridworld.CELL_GOAL) {
                    g.setColor(new Color(22, 163, 74));
                    g.fillRect(x, y, cw, ch);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("SansSerif", Font.BOLD, 14));
                    drawCentered(g, "+1.00", x + cw / 2, y + ch / 2 + 5);
                } else if (type == QlearningGridworld.CELL_TRAP) {
                    g.setColor(new Color(220, 38, 38));
                    g.fillRect(x, y, cw, ch);
                    g.setColor(Color.WHITE);
                    g.setFont(new Font("SansSerif", Font.BOLD, 14));
                    drawCentered(g, "-1.00", x + cw / 2, y + ch / 2 + 5);
                } else {
                    int cx = x + cw / 2;
                    int cy = y + ch / 2;
                    int best = rl.policy(r, c);

                    Polygon topTri = new Polygon(new int[]{x, x + cw, cx}, new int[]{y, y, cy}, 3);
                    Polygon botTri = new Polygon(new int[]{x, x + cw, cx}, new int[]{y + ch, y + ch, cy}, 3);
                    Polygon leftTri = new Polygon(new int[]{x, x, cx}, new int[]{y, y + ch, cy}, 3);
                    Polygon rightTri = new Polygon(new int[]{x + cw, x + cw, cx}, new int[]{y, y + ch, cy}, 3);

                    Polygon[] tris = {topTri, botTri, leftTri, rightTri};
                    int[] tx = {cx, cx, x + 28, x + cw - 28};
                    int[] ty = {y + 26, y + ch - 14, cy + 4, cy + 4};

                    for (int a = 0; a < 4; a++) {
                        double qVal = rl.Q[r][c][a];
                        if (a == best) {
                            g.setColor(new Color(219, 234, 254));
                        } else if (qVal < -0.25) {
                            g.setColor(new Color(254, 226, 226));
                        } else {
                            g.setColor(Color.WHITE);
                        }
                        g.fillPolygon(tris[a]);
                        g.setColor(new Color(203, 213, 225));
                        g.setStroke(new BasicStroke(1.0f));
                        g.drawPolygon(tris[a]);

                        g.setColor(a == best ? new Color(29, 78, 216) : new Color(51, 65, 85));
                        g.setFont(new Font("SansSerif", a == best ? Font.BOLD : Font.PLAIN, 10));
                        drawCentered(g, String.format("%.2f", qVal), tx[a], ty[a]);
                    }
                }

                g.setColor(new Color(51, 65, 85));
                g.setStroke(new BasicStroke(1.8f));
                g.drawRect(x, y, cw, ch);
            }
        }
    }

    private static void drawArrow(Graphics2D g, int cx, int cy, int action, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int len = 18;
        int head = 8;

        if (action == QlearningGridworld.ACT_UP) {
            g.drawLine(cx, cy + len, cx, cy - len);
            g.fillPolygon(new int[]{cx, cx - head, cx + head}, new int[]{cy - len - 4, cy - len + 8, cy - len + 8}, 3);
        } else if (action == QlearningGridworld.ACT_DOWN) {
            g.drawLine(cx, cy - len, cx, cy + len);
            g.fillPolygon(new int[]{cx, cx - head, cx + head}, new int[]{cy + len + 4, cy + len - 8, cy + len - 8}, 3);
        } else if (action == QlearningGridworld.ACT_LEFT) {
            g.drawLine(cx + len, cy, cx - len, cy);
            g.fillPolygon(new int[]{cx - len - 4, cx - len + 8, cx - len + 8}, new int[]{cy, cy - head, cy + head}, 3);
        } else if (action == QlearningGridworld.ACT_RIGHT) {
            g.drawLine(cx - len, cy, cx + len, cy);
            g.fillPolygon(new int[]{cx + len + 4, cx + len - 8, cx + len - 8}, new int[]{cy, cy - head, cy + head}, 3);
        }
    }

    private static void drawCentered(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}
