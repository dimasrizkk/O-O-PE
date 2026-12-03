package com.nangorblast.ui.gui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.HashMap;
import java.util.Map;

/**
 * Font pixel 5x7 bikinan sendiri, biar judul sama label HUD keliatan retro
 * kayak font di buklet tanpa harus bawa file font.
 * Cuma huruf besar, angka, sama beberapa tanda baca.
 */
final class PixelFont {

    static final int GLYPH_W = 5;
    static final int GLYPH_H = 7;

    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    static {
        put('A', " ### ", "#   #", "#   #", "#####", "#   #", "#   #", "#   #");
        put('B', "#### ", "#   #", "#   #", "#### ", "#   #", "#   #", "#### ");
        put('C', " ### ", "#   #", "#    ", "#    ", "#    ", "#   #", " ### ");
        put('D', "#### ", "#   #", "#   #", "#   #", "#   #", "#   #", "#### ");
        put('E', "#####", "#    ", "#    ", "#### ", "#    ", "#    ", "#####");
        put('F', "#####", "#    ", "#    ", "#### ", "#    ", "#    ", "#    ");
        put('G', " ### ", "#   #", "#    ", "# ###", "#   #", "#   #", " ####");
        put('H', "#   #", "#   #", "#   #", "#####", "#   #", "#   #", "#   #");
        put('I', " ### ", "  #  ", "  #  ", "  #  ", "  #  ", "  #  ", " ### ");
        put('J', "  ###", "   # ", "   # ", "   # ", "   # ", "#  # ", " ##  ");
        put('K', "#   #", "#  # ", "# #  ", "##   ", "# #  ", "#  # ", "#   #");
        put('L', "#    ", "#    ", "#    ", "#    ", "#    ", "#    ", "#####");
        put('M', "#   #", "## ##", "# # #", "# # #", "#   #", "#   #", "#   #");
        put('N', "#   #", "##  #", "# # #", "#  ##", "#   #", "#   #", "#   #");
        put('O', " ### ", "#   #", "#   #", "#   #", "#   #", "#   #", " ### ");
        put('P', "#### ", "#   #", "#   #", "#### ", "#    ", "#    ", "#    ");
        put('Q', " ### ", "#   #", "#   #", "#   #", "# # #", "#  # ", " ## #");
        put('R', "#### ", "#   #", "#   #", "#### ", "# #  ", "#  # ", "#   #");
        put('S', " ####", "#    ", "#    ", " ### ", "    #", "    #", "#### ");
        put('T', "#####", "  #  ", "  #  ", "  #  ", "  #  ", "  #  ", "  #  ");
        put('U', "#   #", "#   #", "#   #", "#   #", "#   #", "#   #", " ### ");
        put('V', "#   #", "#   #", "#   #", "#   #", "#   #", " # # ", "  #  ");
        put('W', "#   #", "#   #", "#   #", "# # #", "# # #", "## ##", "#   #");
        put('X', "#   #", "#   #", " # # ", "  #  ", " # # ", "#   #", "#   #");
        put('Y', "#   #", "#   #", " # # ", "  #  ", "  #  ", "  #  ", "  #  ");
        put('Z', "#####", "    #", "   # ", "  #  ", " #   ", "#    ", "#####");
        put('0', " ### ", "#   #", "#  ##", "# # #", "##  #", "#   #", " ### ");
        put('1', "  #  ", " ##  ", "  #  ", "  #  ", "  #  ", "  #  ", " ### ");
        put('2', " ### ", "#   #", "    #", "   # ", "  #  ", " #   ", "#####");
        put('3', "#### ", "    #", "    #", " ### ", "    #", "    #", "#### ");
        put('4', "   # ", "  ## ", " # # ", "#  # ", "#####", "   # ", "   # ");
        put('5', "#####", "#    ", "#### ", "    #", "    #", "#   #", " ### ");
        put('6', " ### ", "#    ", "#    ", "#### ", "#   #", "#   #", " ### ");
        put('7', "#####", "    #", "   # ", "  #  ", " #   ", " #   ", " #   ");
        put('8', " ### ", "#   #", "#   #", " ### ", "#   #", "#   #", " ### ");
        put('9', " ### ", "#   #", "#   #", " ####", "    #", "    #", " ### ");
        put(':', "     ", "  #  ", "  #  ", "     ", "  #  ", "  #  ", "     ");
        put('/', "    #", "    #", "   # ", "  #  ", " #   ", "#    ", "#    ");
        put('-', "     ", "     ", "     ", "#####", "     ", "     ", "     ");
        put('.', "     ", "     ", "     ", "     ", "     ", " ##  ", " ##  ");
        put('!', "  #  ", "  #  ", "  #  ", "  #  ", "  #  ", "     ", "  #  ");
        put('+', "     ", "  #  ", "  #  ", "#####", "  #  ", "  #  ", "     ");
        put('@', " ### ", "#   #", "# ###", "# # #", "# ###", "#    ", " ####");
        put('*', "     ", "# # #", " ### ", "#####", " ### ", "# # #", "     ");
        put('^', "  #  ", " # # ", "#   #", "     ", "     ", "     ", "     ");
    }

    private PixelFont() {
    }

    private static void put(char c, String... rows) {
        GLYPHS.put(c, rows);
    }

    /** Lebar teks dalam pixel layar (ada jarak 1 pixel font antar huruf). */
    static int width(String text, int scale) {
        return text.isEmpty() ? 0 : (text.length() * (GLYPH_W + 1) - 1) * scale;
    }

    static int height(int scale) {
        return GLYPH_H * scale;
    }

    /** Gambar teks, (x, y) itu pojok kiri atas. Huruf kecil otomatis jadi kapital. */
    static void draw(Graphics2D g, String text, int x, int y, int scale, Color color) {
        g.setColor(color);
        int cursor = x;
        for (char c : text.toUpperCase().toCharArray()) {
            String[] rows = GLYPHS.get(c);
            if (rows != null) {
                for (int row = 0; row < GLYPH_H; row++) {
                    for (int col = 0; col < GLYPH_W; col++) {
                        if (rows[row].charAt(col) == '#') {
                            g.fillRect(cursor + col * scale, y + row * scale, scale, scale);
                        }
                    }
                }
            }
            cursor += (GLYPH_W + 1) * scale;
        }
    }

    /** Teks pakai bayangan 1 pixel ke kanan bawah, buat judul. */
    static void drawShadowed(Graphics2D g, String text, int x, int y, int scale, Color color, Color shadow) {
        draw(g, text, x + scale, y + scale, scale, shadow);
        draw(g, text, x, y, scale, color);
    }
}
