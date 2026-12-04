package com.nangorblast.ui.gui;

import com.nangorblast.common.RenderLayer;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.Map;

import static com.nangorblast.ui.gui.GuiTheme.*;

/**
 * Gambar tiap simbol map jadi pixel art. Tile dasar dan karakter standar digambar
 * prosedural, sedangkan DimasGanteng memakai foto pixel art dari resources/dimas.png.
 */
final class TileArt {

    private static final int GRID = 10;
    private static final BufferedImage DIMAS_SPRITE = loadDimasPixelArt();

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
    // pose habis nendang bomb (B02): satu kaki terangkat ke arah tendangan
    private static final String[] PLAYER_KICK_RIGHT = {
            "...kkkk...",
            "..kttttk..",
            ".kttttttk.",
            ".kskssksk.",
            ".kssssssk.",
            "..kssssk..",
            ".kttttttk.",
            ".kttoottkk",
            "..kttttkkk",
            "..kk......"
    };
    private static final String[] PLAYER_KICK_LEFT = {
            "...kkkk...",
            "..kttttk..",
            ".kttttttk.",
            ".kskssksk.",
            ".kssssssk.",
            "..kssssk..",
            ".kttttttk.",
            "kkttoottk.",
            "kkkttttk..",
            "......kk.."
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
    // versi boss pas lagi rentan (badannya pucat)
    private static final String[] BOSS_WEAK = recolor(BOSS, 'd', 'p');
    // fallback jika dimas.png tidak ditemukan
    private static final String[] SECRET_BOSS = recolor(BOSS, 'o', 'b');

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

    private static BufferedImage loadDimasPixelArt() {
        try {
            BufferedImage src = null;
            try (InputStream is = TileArt.class.getResourceAsStream("/dimas.png")) {
                if (is != null) {
                    src = ImageIO.read(is);
                }
            }
            if (src == null) {
                for (String path : new String[]{"src/main/resources/dimas.png", "dimas.png"}) {
                    File f = new File(path);
                    if (f.exists()) {
                        src = ImageIO.read(f);
                        break;
                    }
                }
            }
            if (src == null) {
                return null;
            }

            // Crop persegi bagian wajah & baju pink lalu ubah menjadi pixel art 16x16
            int side = Math.min(src.getWidth(), src.getHeight());
            int cx = (src.getWidth() - side) / 2;
            int cy = Math.max(0, (src.getHeight() - side) / 4);
            BufferedImage cropped = src.getSubimage(cx, cy, side, side);

            BufferedImage pixel = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = pixel.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(cropped, 0, 0, 16, 16, null);
            g2.dispose();
            return pixel;
        } catch (Exception e) {
            return null;
        }
    }

    private static String[] recolor(String[] rows, char from, char to) {
        String[] out = new String[rows.length];
        for (int i = 0; i < rows.length; i++) {
            out[i] = rows[i].replace(from, to);
        }
        return out;
    }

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
                floor(g, x, y, size, col, row);
                drawItem(g, symbol, x, y, size, t, RenderLayer.TILE);
            }
        }
    }

    private static void floor(Graphics2D g, int x, int y, int size, int col, int row) {
        g.setColor((col + row) % 2 == 0 ? CREAM : CREAM_DARK);
        g.fillRect(x, y, size, size);
        int p = size / GRID;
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
        g.setColor(AMBER);
        g.fillRect(x + p * 2, y + p * 2, p * 6, p * 8);
        g.fillRect(x + p * 3, y + p, p * 4, p);
        g.setColor(SHADOW);
        g.fillRect(x + p * 3, y + p * 3, p * 4, p * 7);
        g.fillRect(x + p * 4, y + p * 2, p * 2, p);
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
        float glow = (float) (0.55 + 0.25 * Math.sin(t * 2.5));
        cracks(g, x, y, size, blend(CRUST, LAVA, glow));
    }

    private static void lavaWarning(Graphics2D g, int x, int y, int size, double t) {
        lavaBase(g, x, y, size);
        cracks(g, x, y, size, AMBER);
        if (blinkOn(t)) {
            outline(g, x, y, size, AMBER);
            centeredText(g, "!", x, y, size, Math.max(1, size / 16), CREAM);
        }
    }

    private static void lavaErupting(Graphics2D g, int x, int y, int size, double t) {
        int p = size / GRID;
        g.setColor(LAVA);
        g.fillRect(x, y, size, size);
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

    /**
     * Gambar entitas/bomb/powerup.
     */
    static void drawItem(Graphics2D g, char symbol, int x, int y, int size, double t, RenderLayer layer) {
        if (layer == RenderLayer.WARNING) {
            warningOverlay(g, x, y, size, t);
            return;
        }
        if (layer == RenderLayer.BOSS_ATTACK) {
            bossAttackOverlay(g, x, y, size, t);
            return;
        }
        if (layer == RenderLayer.ENEMY && drawEnemy(g, symbol, x, y, size, t)) {
            return;
        }
        switch (symbol) {
            case 'P' -> sprite(g, PLAYER, x, y, size, bob(t, 0));
            case '>' -> sprite(g, PLAYER_KICK_RIGHT, x, y, size, 0);
            case '<' -> sprite(g, PLAYER_KICK_LEFT, x, y, size, 0);
            case 'o' -> sprite(g, BOMB, x, y, size, 0);
            case 'O' -> sprite(g, PUMPED_BOMB, x, y, size, 0);
            case '@' -> sprite(g, REMOTE_BOMB, x, y, size, 0);
            case '*' -> explosion(g, x, y, size, t);
            case '+', 'f', 's', 'r', 'h' -> powerUp(g, symbol, x, y, size);
            default -> centeredText(g, String.valueOf(symbol), x, y, size, Math.max(1, size / 12), INK);
        }
    }

    private static void bossAttackOverlay(Graphics2D g, int x, int y, int size, double t) {
        int p = Math.max(1, size / GRID);
        g.setColor(DANGER);
        g.fillRect(x, y, size, size);
        boolean pulse = ((int) (t * 14)) % 2 == 0;
        g.setColor(pulse ? LAVA : new Color(185, 20, 45));
        g.fillRect(x + p, y + p, size - 2 * p, size - 2 * p);
    }

    // Hades selalu punya aura merah merona; DimasGanteng ('D') pakai foto pixel dari dimas.png
    private static boolean drawEnemy(Graphics2D g, char symbol, int x, int y, int size, double t) {
        switch (symbol) {
            case 'E' -> sprite(g, ENEMY, x, y, size, bob(t, 1));
            case 'B' -> {
                crimsonAura(g, x, y, size, t, false);
                sprite(g, BOSS, x, y, size, bob(t, 2));
            }
            case '*' -> {
                crimsonAura(g, x, y, size, t, true);
                sprite(g, BOSS, x, y, size, bob(t, 2));
            }
            case '@' -> {
                crimsonAura(g, x, y, size, t, true);
                aura(g, x, y, size, t, PURPLE);
                sprite(g, BOSS, x, y, size, bob(t, 2));
            }
            case 'v', 'V' -> {
                sprite(g, symbol == 'V' ? BOSS : BOSS_WEAK, x, y, size, 0);
                outline(g, x, y, size, SKY);
            }
            case 'G', 'D' -> drawDimasBoss(g, x, y, size, t);
            case 'x' -> { }
            default -> {
                return false;
            }
        }
        return true;
    }

    // Aura merah merona berlapis di sekeliling Hades (melebar keluar tile & berdenyut halus)
    private static void crimsonAura(Graphics2D g, int x, int y, int size, double t, boolean enraged) {
        double pulse = 0.5 + 0.5 * Math.sin(t * (enraged ? 9.0 : 5.0));
        int padOuter = (int) (5 + pulse * 5);
        int padInner = (int) (2 + pulse * 3);

        g.setColor(enraged ? new Color(220, 20, 85, 80) : new Color(255, 25, 45, 70));
        g.fillRect(x - padOuter, y - padOuter, size + 2 * padOuter, size + 2 * padOuter);
        g.setColor(enraged ? new Color(255, 40, 105, 120) : new Color(255, 45, 55, 110));
        g.fillRect(x - padInner, y - padInner, size + 2 * padInner, size + 2 * padInner);
        g.setColor(new Color(255, 85, 85, 145));
        g.fillRect(x, y, size, size);

        // Percikan bara merah merona di pinggir aura
        g.setColor(new Color(255, 130, 140));
        int p = Math.max(2, size / 12);
        int sparkOffset = (int) (pulse * 4);
        g.fillRect(x - sparkOffset, y + size / 4, p, p);
        g.fillRect(x + size + sparkOffset - p, y + size * 2 / 3, p, p);
        g.fillRect(x + size / 2, y - sparkOffset, p, p);
    }

    private static void drawDimasBoss(Graphics2D g, int x, int y, int size, double t) {
        aura(g, x, y, size, t, AMBER);
        int lift = bob(t, 2) * 2;
        if (DIMAS_SPRITE != null) {
            g.setColor(OUTLINE);
            g.fillRect(x + 2, y + 2 - lift, size - 4, size - 4);
            g.drawImage(DIMAS_SPRITE, x + 4, y + 4 - lift, size - 8, size - 8, null);
        } else {
            sprite(g, SECRET_BOSS, x, y, size, bob(t, 2));
        }
    }

    // cahaya di sekitar boss: kotak transparan + percikan di pojok yang berkedip
    private static void aura(Graphics2D g, int x, int y, int size, double t, Color color) {
        int p = Math.max(1, size / GRID);
        boolean big = ((int) (t * 8)) % 2 == 0;
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), big ? 170 : 110));
        g.fillRect(x, y, size, size);
        g.setColor(color);
        int spark = big ? 2 * p : p;
        g.fillRect(x, y, spark, spark);
        g.fillRect(x + size - spark, y, spark, spark);
        g.fillRect(x, y + size - spark, spark, spark);
        g.fillRect(x + size - spark, y + size - spark, spark, spark);
        g.fillRect(x + size / 2 - p / 2, y, p, spark);
        g.fillRect(x + size / 2 - p / 2, y + size - spark, p, spark);
        g.fillRect(x, y + size / 2 - p / 2, spark, p);
        g.fillRect(x + size - spark, y + size / 2 - p / 2, spark, p);
    }

    private static void outline(Graphics2D g, int x, int y, int size, Color color) {
        int p = Math.max(1, size / GRID);
        g.setColor(color);
        g.fillRect(x, y, size, p);
        g.fillRect(x, y + size - p, size, p);
        g.fillRect(x, y, p, size);
        g.fillRect(x + size - p, y, p, size);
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
        centeredText(g, String.valueOf(symbol), x, y, size, Math.max(1, size / 16), INK);
    }

    private static void warningOverlay(Graphics2D g, int x, int y, int size, double t) {
        if (blinkOn(t)) {
            outline(g, x, y, size, DANGER);
        }
    }

    // kedip 3x per detik, dipake warning lava sama warning serangan boss
    private static boolean blinkOn(double t) {
        return ((int) (t * 6)) % 2 == 0;
    }

    private static void centeredText(Graphics2D g, String text, int x, int y, int size, int scale, Color color) {
        PixelFont.draw(g, text, x + (size - PixelFont.width(text, scale)) / 2,
                y + (size - PixelFont.height(scale)) / 2, scale, color);
    }

    private static Color blend(Color a, Color b, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * r),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * r),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * r));
    }
}