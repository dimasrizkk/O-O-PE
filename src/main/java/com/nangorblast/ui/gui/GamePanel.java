package com.nangorblast.ui.gui;

import com.nangorblast.common.RenderLayer;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.GameSnapshot.Hud;
import com.nangorblast.engine.GameSnapshot.RenderItem;
import com.nangorblast.engine.GameSnapshot.TauntBubble;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
    private static final Font PAGE_FONT = new Font(Font.MONOSPACED, Font.BOLD, 16);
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
    private final int baseW;
    private final int baseH;
    private final long startNanos = System.nanoTime();

    private transient volatile GameSnapshot snapshot;
    private volatile String status = "";

    enum View { GAME, MENU, PAGE }

    private volatile View view = View.GAME;
    private transient volatile List<String> menuOptions = List.of();
    private volatile int menuSelected;
    private transient volatile List<String> pageLines = List.of();

    private volatile String bannerTitle;
    private volatile String bannerSub;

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

    void showGame() {
        view = View.GAME;
    }

    void showMenu(List<String> options, int selected) {
        menuOptions = List.copyOf(options);
        menuSelected = selected;
        view = View.MENU;
    }

    void showPage(List<String> lines) {
        pageLines = List.copyOf(lines);
        view = View.PAGE;
    }

    void setBanner(String title, String sub) {
        this.bannerTitle = title;
        this.bannerSub = sub;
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
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            double t = (System.nanoTime() - startNanos) / 1e9;

            g.setColor(INK);
            g.fillRect(0, 0, getWidth(), getHeight());

            double scale = Math.min((double) getWidth() / baseW, (double) getHeight() / baseH);
            g.translate((getWidth() - baseW * scale) / 2, (getHeight() - baseH * scale) / 2);
            g.scale(scale, scale);

            drawBackdrop(g, t);
            drawHeader(g);

            if (view == View.MENU) {
                drawMenu(g, t);
                drawFooter(g);
                return;
            }
            if (view == View.PAGE) {
                drawPage(g);
                drawFooter(g);
                return;
            }

            GameSnapshot snap = snapshot;
            int mapX = MARGIN;
            int mapY = HEADER_H + MARGIN;
            drawMapFrame(g, mapX, mapY);
            if (snap != null) {
                drawMap(g, snap, mapX + BORDER, mapY + BORDER, t);
                drawTauntBubbles(g, snap, mapX + BORDER, mapY + BORDER);
                drawHud(g, snap.hud(), mapX + mapPixelW() + MARGIN, mapY, t);
            }
            drawBanner(g, mapX, mapY);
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

    private void drawMenu(Graphics2D g, double t) {
        int top = HEADER_H + MARGIN;
        char[] cast = {'P', 'o', 'E', 'E', 'B'};
        int size = 64;
        int gap = 24;
        int rowW = cast.length * size + (cast.length - 1) * gap;
        int x = (baseW - rowW) / 2;
        for (char c : cast) {
            TileArt.drawTile(g, '.', x, top + 16, size, 0, 0, t);
            TileArt.drawItem(g, c, x, top + 16, size, t, RenderLayer.ENEMY);
            x += size + gap;
        }

        int btnW = 360;
        int btnH = 56;
        int btnGap = 16;
        int btnX = (baseW - btnW) / 2;
        int y = top + 16 + size + 32;
        List<String> options = menuOptions;
        for (int i = 0; i < options.size(); i++) {
            boolean selected = i == menuSelected;
            g.setColor(SHADOW);
            g.fillRect(btnX + 6, y + 6, btnW, btnH);
            g.setColor(INK);
            g.fillRect(btnX, y, btnW, btnH);
            g.setColor(selected ? LAVA : CREAM_DARK);
            g.fillRect(btnX + 4, y + 4, btnW - 8, btnH - 8);

            String option = options.get(i);
            String sep = option.length() > 14 ? " " : "  ";
            String label = (i + 1) + sep + option;
            int s = 3;
            while (s > 1 && PixelFont.width(label, s) > btnW - 24) {
                s--;
            }

            PixelFont.draw(g, label, btnX + (btnW - PixelFont.width(label, s)) / 2,
                    y + (btnH - PixelFont.height(s)) / 2, s, selected ? CREAM : INK);
            y += btnH + btnGap;
        }
    }

    private void drawPage(Graphics2D g) {
        int x = MARGIN;
        int y = HEADER_H + MARGIN;
        int w = baseW - 2 * MARGIN;
        int h = baseH - FOOTER_H - MARGIN - y;
        g.setColor(SHADOW);
        g.fillRect(x + 6, y + 6, w, h);
        g.setColor(INK);
        g.fillRect(x, y, w, h);
        g.setColor(CREAM_DARK);
        g.fillRect(x + 4, y + 4, w - 8, h - 8);

        List<String> lines = pageLines;
        String title = "";
        List<List<String>> sections = new ArrayList<>();
        for (String line : lines) {
            if (line.startsWith("# ") && title.isEmpty()) {
                title = line.substring(2);
            } else if (line.startsWith("# ")) {
                sections.add(new ArrayList<>(List.of(line)));
            } else if (!sections.isEmpty() && !line.isBlank()) {
                List<String> section = sections.get(sections.size() - 1);
                String text = line.strip();
                if (section.size() > 1 && Character.isLowerCase(text.charAt(0))) {
                    section.set(section.size() - 1, section.get(section.size() - 1).strip() + " " + text);
                } else {
                    section.add(line);
                }
            }
        }

        PixelFont.draw(g, title, x + 24, y + 20, 3, LAVA);
        g.setColor(LAVA);
        g.fillRect(x + 24, y + 20 + PixelFont.height(3) + 10, w - 48, 3);

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(PAGE_FONT);
        int colTop = y + 20 + PixelFont.height(3) + 28;
        int colW = (w - 48 - 32) / 2;
        int half = (sections.size() + 1) / 2;
        drawColumn(g, sections.subList(0, half), x + 24, colTop, colW);
        drawColumn(g, sections.subList(half, sections.size()), x + 24 + colW + 32, colTop, colW);
    }

    private void drawColumn(Graphics2D g, List<List<String>> sections, int x, int y, int width) {
        FontMetrics fm = g.getFontMetrics();
        int cy = y;
        for (List<String> section : sections) {
            PixelFont.draw(g, section.get(0).substring(2), x, cy, 3, INK);
            cy += PixelFont.height(3) + 14;
            for (String line : section.subList(1, section.size())) {
                for (String part : wrap(line.strip(), fm, width - 12)) {
                    g.setColor(INK);
                    g.drawString(part, x + 12, cy + 15);
                    cy += 23;
                }
            }
            cy += 22;
        }
    }

    private static List<String> wrap(String text, FontMetrics fm, int width) {
        List<String> out = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            String next = current.isEmpty() ? word : current + " " + word;
            if (fm.stringWidth(next) > width && !current.isEmpty()) {
                out.add(current.toString());
                current = new StringBuilder("  " + word);
            } else {
                current = new StringBuilder(next);
            }
        }
        out.add(current.toString());
        return out;
    }

    private void drawBackdrop(Graphics2D g, double t) {
        int bandH = 24;
        Color[] sky = {
                new Color(0x241A2E), new Color(0x2C1C2E), new Color(0x36202D),
                new Color(0x43232B), new Color(0x522628), new Color(0x632A24),
                new Color(0x742F20), new Color(0x86361C)
        };
        int skyBottom = baseH * 3 / 4;
        for (int y = 0; y < skyBottom; y += bandH) {
            int i = Math.min(sky.length - 1, y * sky.length / skyBottom);
            g.setColor(sky[i]);
            g.fillRect(0, y, baseW, bandH);
        }

        int step = 8;
        g.setColor(new Color(0x3A2433));
        for (int x = 0; x < baseW; x += step) {
            int top = (int) (baseH * 0.58 + 40 * Math.sin(x / 90.0) + 22 * Math.sin(x / 37.0 + 1));
            g.fillRect(x, top - top % step, step, baseH);
        }

        int cx = (int) (baseW * 0.8);
        int peak = (int) (baseH * 0.36);
        for (int x = cx - 300; x < cx + 300; x += step) {
            int dist = Math.abs(x - cx);
            int top = dist < 28 ? peak + 8 : peak + (int) ((dist - 28) * 0.85);
            g.setColor(x < cx ? new Color(0x2E2030) : new Color(0x26192A));
            g.fillRect(x, top - top % step, step, baseH);
        }
        float glow = (float) (0.6 + 0.4 * Math.sin(t * 2));
        g.setColor(new Color(LAVA.getRed(), LAVA.getGreen(), LAVA.getBlue(), (int) (120 + 100 * glow)));
        g.fillRect(cx - 24, peak, 48, 10);
        g.setColor(FLAME);
        g.fillRect(cx - 16, peak, 32, 4);
        g.setColor(LAVA);
        int lx = cx - 4;
        for (int y = peak + 10; y < baseH; y += step) {
            lx += (int) Math.round(Math.sin(y / 23.0) * 4);
            g.fillRect(lx, y, step, step);
        }

        g.setColor(SHADOW);
        for (int x = 0; x < baseW; x += step) {
            int top = (int) (baseH * 0.82 + 14 * Math.sin(x / 50.0 + 2));
            g.fillRect(x, top - top % step, step, baseH);
        }

        for (int i = 0; i < 36; i++) {
            int ex = (i * 137 + (int) (8 * Math.sin(t + i))) % baseW;
            int range = baseH / 2;
            int ey = baseH - (int) ((t * (18 + i % 5 * 6) + i * 53) % range);
            g.setColor(i % 3 == 0 ? FLAME : (i % 3 == 1 ? AMBER : LAVA));
            g.fillRect(ex, ey, 3, 3);
        }
    }

    private void drawBanner(Graphics2D g, int mapX, int mapY) {
        String title = bannerTitle;
        if (title == null) {
            return;
        }
        String sub = bannerSub == null ? "" : bannerSub;
        g.setColor(new Color(INK.getRed(), INK.getGreen(), INK.getBlue(), 190));
        g.fillRect(mapX, mapY, mapPixelW(), mapPixelH());

        int boxH = 140;
        int boxY = mapY + (mapPixelH() - boxH) / 2;
        g.setColor(INK);
        g.fillRect(mapX, boxY, mapPixelW(), boxH);
        g.setColor(LAVA);
        g.fillRect(mapX, boxY, mapPixelW(), 4);
        g.fillRect(mapX, boxY + boxH - 4, mapPixelW(), 4);

        int titleScale = 7;
        PixelFont.drawShadowed(g, title, mapX + (mapPixelW() - PixelFont.width(title, titleScale)) / 2,
                boxY + 24, titleScale, LAVA, OUTLINE);
        int subScale = 2;
        PixelFont.draw(g, sub, mapX + (mapPixelW() - PixelFont.width(sub, subScale)) / 2,
                boxY + 24 + PixelFont.height(titleScale) + 20, subScale, CREAM);
    }

    private void drawMapFrame(Graphics2D g, int x, int y) {
        g.setColor(SHADOW);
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
        snap.items().stream()
                .sorted(Comparator.comparing(RenderItem::layer))
                .forEach(item -> TileArt.drawItem(g, item.symbol(),
                        ox + item.position().x() * TILE, oy + item.position().y() * TILE,
                        TILE, t, item.layer()));
    }

    /** Menggambar bubble chat pixel art taunting di atas kepala NormalEnemy. */
    private void drawTauntBubbles(Graphics2D g, GameSnapshot snap, int ox, int oy) {
        for (TauntBubble taunt : snap.taunts()) {
            String text = taunt.text();
            if (text == null || text.isBlank()) {
                continue;
            }
            List<String> lines = new ArrayList<>();
            StringBuilder cur = new StringBuilder();
            for (String word : text.split(" ")) {
                if (cur.length() + word.length() + 1 > 18 && !cur.isEmpty()) {
                    lines.add(cur.toString());
                    cur = new StringBuilder(word);
                } else {
                    if (!cur.isEmpty()) {
                        cur.append(' ');
                    }
                    cur.append(word);
                }
            }
            if (!cur.isEmpty()) {
                lines.add(cur.toString());
            }

            int scale = 1;
            int maxW = 0;
            for (String line : lines) {
                maxW = Math.max(maxW, PixelFont.width(line, scale));
            }
            int boxW = maxW + 12;
            int boxH = lines.size() * (PixelFont.height(scale) + 3) + 8;

            int enemyCenterX = ox + taunt.position().x() * TILE + TILE / 2;
            int enemyTopY = oy + taunt.position().y() * TILE;
            int bx = Math.max(ox + 2, Math.min(ox + mapCols * TILE - boxW - 2, enemyCenterX - boxW / 2));
            int by = Math.max(HEADER_H + 4, enemyTopY - boxH - 8);

            // Kotak bubble pixel art
            g.setColor(OUTLINE);
            g.fillRect(bx + 2, by + 2, boxW, boxH);
            g.fillRect(bx, by, boxW, boxH);
            g.setColor(CREAM);
            g.fillRect(bx + 2, by + 2, boxW - 4, boxH - 4);

            // Ekor bubble menunjuk ke kepala enemy
            int tailX = Math.max(bx + 6, Math.min(bx + boxW - 10, enemyCenterX - 3));
            g.setColor(OUTLINE);
            g.fillRect(tailX, by + boxH, 6, 4);
            g.fillRect(tailX + 2, by + boxH + 4, 2, 2);
            g.setColor(CREAM);
            g.fillRect(tailX + 2, by + boxH - 2, 2, 4);

            int ty = by + 5;
            for (String line : lines) {
                PixelFont.draw(g, line, bx + 6, ty, scale, INK);
                ty += PixelFont.height(scale) + 3;
            }
        }
    }

    private void drawHud(Graphics2D g, Hud hud, int x, int y, double t) {
        int h = mapPixelH();
        g.setColor(SHADOW);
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
        GameSnapshot snap = snapshot;
        if (view == View.GAME && snap != null && snap.hud() != null && snap.hud().remoteUnlocked()) {
            msg = msg.replace("N/E ganti bomb", "N/E/R ganti bomb");
        }
        if (!msg.isEmpty()) {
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