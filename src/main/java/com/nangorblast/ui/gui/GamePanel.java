package com.nangorblast.ui.gui;

import com.nangorblast.common.RenderLayer;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.GameSnapshot.Hud;
import com.nangorblast.engine.GameSnapshot.RenderItem;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Comparator;

import static com.nangorblast.ui.gui.GuiTheme.*;

/**
 * Panel utama GUI: judul di atas, map di kiri, HUD di kanan, pesan status di bawah.
 * Isinya cuma gambar dari {@link GameSnapshot} terakhir, ga ngubah state game sama sekali.
 */
class GamePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int TILE = 48;
    private static final int MARGIN = 24;
    private static final int HEADER_H = 64;
    private static final int FOOTER_H = 40;
    private static final int BORDER = 6;
    private static final int HUD_W = 232;
    private static final int LOW_TIME_SECONDS = 30;
    private static final Font STATUS_FONT = new Font(Font.MONOSPACED, Font.BOLD, 14);
    private static final String[] HEART = {
            ".##.##.",
            "#######",
            "#######",
            ".#####.",
            "..###..",
            "...#..."
    };

    private final int mapCols;
    private final int mapRows;
    // ukuran "asli" panel; kalau jendelanya digedein, semuanya discale dari ukuran ini
    private final int baseW;
    private final int baseH;
    private final long startNanos = System.nanoTime();

    private transient volatile GameSnapshot snapshot;
    private volatile String status = "";

    GamePanel(int mapCols, int mapRows) {
        this.mapCols = mapCols;
        this.mapRows = mapRows;
        this.baseW = MARGIN + mapPixelW() + MARGIN + HUD_W + MARGIN;
        this.baseH = HEADER_H + MARGIN + mapPixelH() + MARGIN + FOOTER_H;
        setPreferredSize(new Dimension(baseW, baseH));
        setBackground(INK);
    }

    void setSnapshot(GameSnapshot snapshot) {
        this.snapshot = snapshot;
    }

    void setStatus(String status) {
        this.status = status == null ? "" : status;
    }

    private int mapPixelW() {
        return mapCols * TILE + 2 * BORDER;
    }

    private int mapPixelH() {
        return mapRows * TILE + 2 * BORDER;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            // pixel art harus tajam, jadi antialias dimatiin
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            double t = (System.nanoTime() - startNanos) / 1e9;

            // sisa ruang di pinggir (pas fullscreen / diresize) diisi warna gelap
            g.setColor(INK);
            g.fillRect(0, 0, getWidth(), getHeight());

            // scale biar pas sama ukuran jendela, rasionya tetap, posisinya di tengah
            double scale = Math.min((double) getWidth() / baseW, (double) getHeight() / baseH);
            g.translate((getWidth() - baseW * scale) / 2, (getHeight() - baseH * scale) / 2);
            g.scale(scale, scale);

            g.setColor(CREAM);
            g.fillRect(0, 0, baseW, baseH);
            drawHeader(g);

            GameSnapshot snap = snapshot;
            int mapX = MARGIN;
            int mapY = HEADER_H + MARGIN;
            drawMapFrame(g, mapX, mapY);
            if (snap != null) {
                drawMap(g, snap, mapX + BORDER, mapY + BORDER, t);
                drawHud(g, snap.hud(), mapX + mapPixelW() + MARGIN, mapY, t);
            }
            drawFooter(g);
        } finally {
            g.dispose();
        }
    }

    private void drawHeader(Graphics2D g) {
        g.setColor(INK);
        g.fillRect(0, 0, baseW, HEADER_H);
        g.setColor(LAVA);
        g.fillRect(0, HEADER_H - 4, baseW, 4);

        int titleScale = 4;
        int titleY = (HEADER_H - 4 - PixelFont.height(titleScale)) / 2;
        PixelFont.drawShadowed(g, "NANGOR BLAST", MARGIN, titleY, titleScale, CREAM, OUTLINE);

        String sub = "MAP C RED MOUNTAIN";
        int subScale = 2;
        int subX = baseW - MARGIN - PixelFont.width(sub, subScale);
        PixelFont.draw(g, sub, subX, (HEADER_H - 4 - PixelFont.height(subScale)) / 2, subScale, AMBER);
    }

    private void drawMapFrame(Graphics2D g, int x, int y) {
        // bayangan kotak kayak kartu di buklet
        g.setColor(CREAM_SHADE);
        g.fillRect(x + 6, y + 6, mapPixelW(), mapPixelH());
        g.setColor(INK);
        g.fillRect(x, y, mapPixelW(), mapPixelH());
    }

    private void drawMap(Graphics2D g, GameSnapshot snap, int ox, int oy, double t) {
        for (int row = 0; row < snap.height(); row++) {
            for (int col = 0; col < snap.width(); col++) {
                TileArt.drawTile(g, snap.tileAt(col, row), ox + col * TILE, oy + row * TILE, TILE, col, row, t);
            }
        }
        // urutan layer sama kayak LanternaRenderer: yang di belakang enum digambar paling atas
        snap.items().stream()
                .sorted(Comparator.comparing(RenderItem::layer))
                .forEach(item -> TileArt.drawItem(g, item.symbol(),
                        ox + item.position().x() * TILE, oy + item.position().y() * TILE,
                        TILE, t, item.layer()));
    }

    private void drawHud(Graphics2D g, Hud hud, int x, int y, double t) {
        int h = mapPixelH();
        g.setColor(CREAM_SHADE);
        g.fillRect(x + 6, y + 6, HUD_W, h);
        g.setColor(INK);
        g.fillRect(x, y, HUD_W, h);
        g.setColor(CREAM_DARK);
        g.fillRect(x + 4, y + 4, HUD_W - 8, h - 8);

        g.setColor(LAVA);
        g.fillRect(x + 4, y + 4, HUD_W - 8, 32);
        PixelFont.draw(g, "STATUS", x + 16, y + 13, 2, CREAM);

        int lx = x + 16;
        int vx = x + 104;
        int cy = y + 52;
        int line = 26;

        PixelFont.draw(g, "NYAWA", lx, cy, 2, INK);
        for (int i = 0; i < hud.lives(); i++) {
            heart(g, vx + i * 22, cy - 1);
        }
        cy += line;

        row(g, "SCORE", String.valueOf(hud.score()), lx, vx, cy, LAVA);
        cy += line;

        boolean lowTime = hud.remainingSeconds() <= LOW_TIME_SECONDS;
        boolean blinkOff = lowTime && ((int) (t * 4)) % 2 == 1;
        row(g, "WAKTU", formatTime(hud.remainingSeconds()), lx, vx, cy, blinkOff ? CREAM_DARK : (lowTime ? DANGER : LAVA));
        cy += line + 8;

        divider(g, x, cy - 10);
        row(g, "BOMB", hud.selectedBomb(), lx, vx, cy, LAVA);
        cy += line;
        row(g, "AKTIF", hud.activeBombs() + "/" + hud.bombCapacity(), lx, vx, cy, LAVA);
        cy += line;
        row(g, "RANGE", String.valueOf(hud.blastRange()), lx, vx, cy, LAVA);
        cy += line + 8;

        if (hud.bossStatus() != null) {
            divider(g, x, cy - 10);
            row(g, "BOSS", hud.bossStatus(), lx, vx, cy, PURPLE);
            cy += line + 8;
        }

        divider(g, x, cy - 10);
        cy += 2;
        cy = legend(g, lx, cy, 'P', "PLAYER", 'E', "ENEMY");
        cy = legend(g, lx, cy, 'B', "HADES", 'X', "EXIT");
        cy = legend(g, lx, cy, 'D', "BLOCK", 'H', "LAVA");
        legend(g, lx, cy, 'o', "BOMB", '^', "ERUPSI");
    }

    private void row(Graphics2D g, String label, String value, int lx, int vx, int y, Color valueColor) {
        PixelFont.draw(g, label, lx, y, 2, INK);
        PixelFont.draw(g, value, vx, y, 2, valueColor);
    }

    private void divider(Graphics2D g, int x, int y) {
        g.setColor(CREAM_SHADE);
        g.fillRect(x + 16, y, HUD_W - 32, 2);
    }

    // dua contoh tile kecil per baris biar legendanya muat
    private int legend(Graphics2D g, int x, int y, char a, String labelA, char b, String labelB) {
        int size = 20;
        miniTile(g, a, x, y, size);
        PixelFont.draw(g, labelA, x + size + 6, y + 6, 1, INK);
        int x2 = x + 104;
        miniTile(g, b, x2, y, size);
        PixelFont.draw(g, labelB, x2 + size + 6, y + 6, 1, INK);
        return y + size + 8;
    }

    private void miniTile(Graphics2D g, char symbol, int x, int y, int size) {
        boolean isItem = "PEBo".indexOf(symbol) >= 0;
        if (isItem) {
            TileArt.drawTile(g, '.', x, y, size, 0, 0, 0);
            TileArt.drawItem(g, symbol, x, y, size, 0, RenderLayer.ENEMY);
        } else {
            TileArt.drawTile(g, symbol, x, y, size, 0, 0, 0);
        }
    }

    private void heart(Graphics2D g, int x, int y) {
        int p = 2;
        g.setColor(DANGER);
        for (int r = 0; r < HEART.length; r++) {
            for (int c = 0; c < HEART[r].length(); c++) {
                if (HEART[r].charAt(c) == '#') {
                    g.fillRect(x + c * p, y + r * p + 1, p, p);
                }
            }
        }
    }

    private void drawFooter(Graphics2D g) {
        int y = baseH - FOOTER_H;
        g.setColor(INK);
        g.fillRect(0, y, baseW, FOOTER_H);
        g.setColor(LAVA);
        g.fillRect(0, y, baseW, 3);
        String msg = status;
        if (!msg.isEmpty()) {
            // pesan status bisa panjang dan ada huruf kecil, jadi pakai font biasa aja
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(STATUS_FONT);
            g.setColor(CREAM);
            g.drawString(msg, MARGIN, y + 26);
        }
    }

    static String formatTime(int totalSeconds) {
        int clamped = Math.max(0, totalSeconds);
        return String.format("%02d:%02d", clamped / 60, clamped % 60);
    }
}
