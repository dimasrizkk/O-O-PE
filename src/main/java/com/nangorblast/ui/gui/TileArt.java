package com.nangorblast.ui.gui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Map;

import static com.nangorblast.ui.gui.GuiTheme.*;

/**
 * Gambar tiap simbol map jadi pixel art. Semua digambar pakai kode
 * (fillRect), jadi ga perlu file gambar di resources.
 *
 * Tile dasar (lantai, tembok, block, lava, exit) digambar prosedural,
 * karakter (player, enemy, boss, bomb) pakai sprite 10x10.
 */
final class TileArt {

    private static final int GRID = 10;

    // sprite 10x10, tiap huruf itu warna (lihat PALETTE), '.' transparan
    private static final String[] PLAYER = {
            "...kkkk...",
            "..kttttk..",
            ".kttttttk.",
            ".kskssksk.",
            ".kssssssk.",
            "..kssssk..",
            ".kttttttk.",
            ".kttoottk.",
            "..kttttk..",
            "..kk..kk.."
    };
    private static final String[] ENEMY = {
            "..........",
            "...kkkk...",
            "..kppppk..",
            ".kppppppk.",
            ".kpoppopk.",
            ".kppppppk.",
            ".kppkkppk.",
            "kppppppppk",
            "kppppppppk",
            ".kkkkkkkk."
    };
    private static final String[] BOSS = {
            "..y.yy.y..",
            ".yoyooyoy.",
            ".kooooook.",
            "kddddddddk",
            "kdooddoodk",
            "kddddddddk",
            "kdddwwdddk",
            ".kddddddk.",
            "kddddddddk",
            "kkkkkkkkkk"
    };
    private static final String[] BOMB = {
            "......ay..",
            ".....k.a..",
            "...kkkk...",
            "..kddddk..",
            ".kdwddddk.",
            ".kddddddk.",
            ".kddddddk.",
            ".kddddddk.",
            "..kddddk..",
            "...kkkk..."
    };
    private static final String[] PUMPED_BOMB = {
            ".....ay...",
            "....k.a...",
            "..kkkkkk..",
            ".krrrrrrk.",
            "krwrrrrrrk",
            "krrrrrrrrk",
            "krrrrrrrrk",
            "krrrrrrrrk",
            ".krrrrrrk.",
            "..kkkkkk.."
    };
    private static final String[] REMOTE_BOMB = {
            "....kk....",
            "....bk....",
            "...kkkk...",
            "..kddddk..",
            ".kdwddddk.",
            ".kddbbddk.",
            ".kddbbddk.",
            ".kddddddk.",
            "..kddddk..",
            "...kkkk..."
    };

    private static final Map<Character, Color> PALETTE = Map.ofEntries(
            Map.entry('k', OUTLINE),
            Map.entry('t', TEAL),
            Map.entry('s', SKIN),
            Map.entry('o', LAVA),
            Map.entry('p', PURPLE),
            Map.entry('y', FLAME),
            Map.entry('a', AMBER),
            Map.entry('d', SHADOW),
            Map.entry('w', CREAM),
            Map.entry('r', DANGER),
            Map.entry('b', SKY)
    );

    private TileArt() {
    }

    // ---------- tile dasar ----------

    /** Gambar tile dasar. t = waktu dalam detik, dipake buat animasi lava. */
    static void drawTile(Graphics2D g, char symbol, int x, int y, int size, int col, int row, double t) {
        switch (symbol) {
            case '#' -> wall(g, x, y, size);
            case 'D' -> brick(g, x, y, size);
            case 'X' -> exit(g, x, y, size, col, row);
            case 'H' -> lavaDormant(g, x, y, size, t);
            case '!' -> lavaWarning(g, x, y, size, t);
            case '^' -> lavaErupting(g, x, y, size, t);
            case '.', ' ' -> floor(g, x, y, size, col, row);
            default -> {
                // simbol yang belum ada gambarnya: lantai + hurufnya aja
                floor(g, x, y, size, col, row);
                drawItem(g, symbol, x, y, size, t, false);
            }
        }
    }

    private static void floor(Graphics2D g, int x, int y, int size, int col, int row) {
        g.setColor((col + row) % 2 == 0 ? CREAM : CREAM_DARK);
        g.fillRect(x, y, size, size);
        int p = size / GRID;
        // titik-titik kecil biar lantainya ga terlalu polos
        g.setColor(CREAM_SHADE);
        g.fillRect(x + p * 2, y + p * 3, p, p);
        g.fillRect(x + p * 7, y + p * 7, p, p);
    }

    private static void wall(Graphics2D g, int x, int y, int size) {
        int p = size / GRID;
        g.setColor(WALL);
        g.fillRect(x, y, size, size);
        g.setColor(WALL_LIGHT);
        g.fillRect(x, y, size, p);
        g.fillRect(x, y, p, size);
        g.setColor(OUTLINE);
        g.fillRect(x, y + size - p, size, p);
        g.fillRect(x + size - p, y, p, size);
        // garis batu
        g.fillRect(x, y + size / 2 - p / 2, size, p);
        g.fillRect(x + size / 2, y + p, p, size / 2 - p);
        g.fillRect(x + size / 4, y + size / 2, p, size / 2 - p);
    }

    private static void brick(Graphics2D g, int x, int y, int size) {
        int p = size / GRID;
        g.setColor(BRICK);
        g.fillRect(x, y, size, size);
        g.setColor(MORTAR);
        int third = size / 3;
        for (int i = 1; i < 3; i++) {
            g.fillRect(x, y + i * third, size, p);
        }
        // sambungan bata selang-seling tiap baris
        g.fillRect(x + size / 2, y, p, third);
        g.fillRect(x + size / 4, y + third, p, third);
        g.fillRect(x + size * 3 / 4, y + third, p, third);
        g.fillRect(x + size / 2, y + third * 2, p, size - third * 2);
        g.setColor(BRICK_LIGHT);
        g.fillRect(x + p, y + p, size / 2 - 2 * p, p);
        g.fillRect(x + size / 4 + 2 * p, y + third + 2 * p, size / 2 - 3 * p, p);
        g.setColor(MORTAR);
        g.drawRect(x, y, size - 1, size - 1);
    }

    private static void exit(Graphics2D g, int x, int y, int size, int col, int row) {
        floor(g, x, y, size, col, row);
        int p = size / GRID;
        // pintu gua: bingkai amber, dalamnya gelap
        g.setColor(AMBER);
        g.fillRect(x + p * 2, y + p * 2, p * 6, p * 8);
        g.fillRect(x + p * 3, y + p, p * 4, p);
        g.setColor(SHADOW);
        g.fillRect(x + p * 3, y + p * 3, p * 4, p * 7);
        g.fillRect(x + p * 4, y + p * 2, p * 2, p);
        // panah ke atas = jalan keluar
        g.setColor(CREAM);
        g.fillRect(x + p * 4 + p / 2, y + p * 5, p, p * 3);
        g.fillRect(x + p * 4, y + p * 5, p * 2, p);
        g.fillRect(x + p * 4 + p / 2, y + p * 4, p, p);
    }

    private static void lavaBase(Graphics2D g, int x, int y, int size) {
        int p = size / GRID;
        g.setColor(CRUST);
        g.fillRect(x, y, size, size);
        g.setColor(CRUST_LIGHT);
        g.fillRect(x + p, y + p, p * 3, p * 2);
        g.fillRect(x + p * 6, y + p * 5, p * 3, p * 2);
        g.fillRect(x + p * 2, y + p * 7, p * 2, p * 2);
    }

    private static void cracks(Graphics2D g, int x, int y, int size, Color color) {
        int p = size / GRID;
        g.setColor(color);
        g.fillRect(x + p * 4, y, p, p * 3);
        g.fillRect(x + p * 4, y + p * 3, p * 3, p);
        g.fillRect(x + p * 6, y + p * 4, p, p * 2);
        g.fillRect(x, y + p * 5, p * 3, p);
        g.fillRect(x + p * 3, y + p * 6, p, p * 4);
    }

    private static void lavaDormant(Graphics2D g, int x, int y, int size, double t) {
        lavaBase(g, x, y, size);
        // retakan nyala pelan-pelan biar keliatan "hidup"
        float glow = (float) (0.55 + 0.25 * Math.sin(t * 2.5));
        cracks(g, x, y, size, blend(CRUST, LAVA, glow));
    }

    private static void lavaWarning(Graphics2D g, int x, int y, int size, double t) {
        lavaBase(g, x, y, size);
        cracks(g, x, y, size, AMBER);
        boolean on = ((int) (t * 6)) % 2 == 0;
        if (on) {
            int p = size / GRID;
            g.setColor(AMBER);
            g.fillRect(x, y, size, p);
            g.fillRect(x, y + size - p, size, p);
            g.fillRect(x, y, p, size);
            g.fillRect(x + size - p, y, p, size);
            int s = Math.max(1, size / 16);
            int w = PixelFont.width("!", s);
            PixelFont.draw(g, "!", x + (size - w) / 2, y + (size - PixelFont.height(s)) / 2, s, CREAM);
        }
    }

    private static void lavaErupting(Graphics2D g, int x, int y, int size, double t) {
        int p = size / GRID;
        g.setColor(LAVA);
        g.fillRect(x, y, size, size);
        // lidah api naik turun
        int phase = (int) (t * 10);
        for (int i = 0; i < GRID; i += 2) {
            int h = 3 + ((i + phase) % 4);
            g.setColor(FLAME);
            g.fillRect(x + i * p, y + size - h * p, p * 2, h * p);
            g.setColor(CREAM);
            g.fillRect(x + i * p + p / 2, y + size - (h - 2) * p, p, (h - 3) * p);
        }
        g.setColor(DANGER);
        g.fillRect(x, y, size, p);
    }

    // ---------- objek di atas tile ----------

    /** Gambar entitas/bomb/power-up. warning = layer WARNING, digambar sebagai overlay. */
    static void drawItem(Graphics2D g, char symbol, int x, int y, int size, double t, boolean warning) {
        if (warning) {
            warningOverlay(g, x, y, size, t);
            return;
        }
        switch (symbol) {
            case 'P' -> sprite(g, PLAYER, x, y, size, bob(t, 0));
            case 'E' -> sprite(g, ENEMY, x, y, size, bob(t, 1));
            case 'B' -> sprite(g, BOSS, x, y, size, bob(t, 2));
            case 'o' -> sprite(g, BOMB, x, y, size, 0);
            case 'O' -> sprite(g, PUMPED_BOMB, x, y, size, 0);
            case '@' -> sprite(g, REMOTE_BOMB, x, y, size, 0);
            case '*' -> explosion(g, x, y, size, t);
            case '+', 'f', 's', 'r', 'h' -> powerUp(g, symbol, x, y, size);
            default -> {
                int s = Math.max(1, size / 12);
                String text = String.valueOf(symbol);
                PixelFont.draw(g, text, x + (size - PixelFont.width(text, s)) / 2,
                        y + (size - PixelFont.height(s)) / 2, s, INK);
            }
        }
    }

    // naik turun 1 pixel biar karakternya ga kaku
    private static int bob(double t, int offset) {
        return ((int) (t * 3) + offset) % 2;
    }

    private static void sprite(Graphics2D g, String[] rows, int x, int y, int size, int lift) {
        int p = size / GRID;
        int ox = x + (size - p * GRID) / 2;
        int oy = y + (size - p * GRID) / 2 - lift * p / 2;
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int c = 0; c < row.length(); c++) {
                Color color = PALETTE.get(row.charAt(c));
                if (color != null) {
                    g.setColor(color);
                    g.fillRect(ox + c * p, oy + r * p, p, p);
                }
            }
        }
    }

    private static void explosion(Graphics2D g, int x, int y, int size, double t) {
        int p = size / GRID;
        boolean big = ((int) (t * 12)) % 2 == 0;
        g.setColor(LAVA);
        g.fillRect(x + p, y + p, size - 2 * p, size - 2 * p);
        g.setColor(FLAME);
        int inset = big ? 2 : 3;
        g.fillRect(x + inset * p, y + inset * p, size - 2 * inset * p, size - 2 * inset * p);
        g.setColor(CREAM);
        g.fillRect(x + 4 * p, y + 4 * p, 2 * p, 2 * p);
    }

    private static void powerUp(Graphics2D g, char symbol, int x, int y, int size) {
        int p = size / GRID;
        g.setColor(OUTLINE);
        g.fillRect(x + 2 * p, y + 2 * p, 6 * p, 6 * p);
        g.setColor(AMBER);
        g.fillRect(x + 2 * p + p / 2, y + 2 * p + p / 2, 5 * p, 5 * p);
        int s = Math.max(1, size / 16);
        String text = String.valueOf(symbol);
        PixelFont.draw(g, text, x + (size - PixelFont.width(text, s)) / 2,
                y + (size - PixelFont.height(s)) / 2, s, INK);
    }

    private static void warningOverlay(Graphics2D g, int x, int y, int size, double t) {
        if (((int) (t * 6)) % 2 != 0) {
            return;
        }
        int p = size / GRID;
        g.setColor(DANGER);
        g.fillRect(x, y, size, p);
        g.fillRect(x, y + size - p, size, p);
        g.fillRect(x, y, p, size);
        g.fillRect(x + size - p, y, p, size);
    }

    private static Color blend(Color a, Color b, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * r),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * r),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * r));
    }
}
