package com.nangorblast.ui;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.TextColor.ANSI;

import java.util.Map;

import static java.util.Map.entry;

/**
 * Warna untuk setiap simbol legenda F07.2. Semua keputusan visual simbol
 * dikumpulkan di sini supaya mudah diubah.
 */
public final class SymbolTheme {

    /** Simbol bomb; tidak ada di legenda spek, jadi dipilih yang tidak bentrok. */
    public static final char NORMAL_BOMB = 'o';
    public static final char PUMPED_BOMB = 'O';
    public static final char REMOTE_BOMB = '@';

    /** Player sedang pose "habis nendang" (B02): kaki terangkat ke kanan / ke kiri. */
    public static final char PLAYER_KICK_RIGHT = '>';
    public static final char PLAYER_KICK_LEFT = '<';

    public record Style(TextColor foreground, TextColor background, boolean bold) {
    }

    private static final Style DEFAULT = new Style(ANSI.WHITE, ANSI.BLACK, false);

    private static final Map<Character, Style> STYLES = Map.ofEntries(
            // Map dan block
            entry('#', new Style(ANSI.WHITE_BRIGHT, ANSI.BLACK_BRIGHT, false)),
            entry('D', new Style(ANSI.BLACK, ANSI.YELLOW, true)),
            entry('R', new Style(ANSI.BLACK, ANSI.YELLOW_BRIGHT, true)),
            entry('.', new Style(ANSI.BLACK_BRIGHT, ANSI.BLACK, false)),
            entry('X', new Style(ANSI.GREEN_BRIGHT, ANSI.BLACK, true)),
            entry('H', new Style(ANSI.YELLOW, ANSI.RED, true)),
            // Entitas
            entry('P', new Style(ANSI.CYAN_BRIGHT, ANSI.BLACK, true)),
            entry(PLAYER_KICK_RIGHT, new Style(ANSI.CYAN_BRIGHT, ANSI.BLACK, true)),
            entry(PLAYER_KICK_LEFT, new Style(ANSI.CYAN_BRIGHT, ANSI.BLACK, true)),
            entry('E', new Style(ANSI.RED_BRIGHT, ANSI.BLACK, true)),
            entry('B', new Style(ANSI.MAGENTA_BRIGHT, ANSI.BLACK, true)),
            // Bomb, ledakan, peringatan
            entry(NORMAL_BOMB, new Style(ANSI.WHITE_BRIGHT, ANSI.BLACK, true)),
            entry(PUMPED_BOMB, new Style(ANSI.MAGENTA, ANSI.BLACK, true)),
            entry(REMOTE_BOMB, new Style(ANSI.BLUE_BRIGHT, ANSI.BLACK, true)),
            entry('*', new Style(ANSI.YELLOW_BRIGHT, ANSI.RED, true)),
            entry('!', new Style(ANSI.RED_BRIGHT, ANSI.BLACK, true)),
            // Power-Up
            entry('+', new Style(ANSI.GREEN, ANSI.BLACK, true)),
            entry('f', new Style(ANSI.GREEN, ANSI.BLACK, true)),
            entry('s', new Style(ANSI.GREEN, ANSI.BLACK, true)),
            entry('r', new Style(ANSI.GREEN, ANSI.BLACK, true)),
            entry('h', new Style(ANSI.GREEN, ANSI.BLACK, true))
    );

    private SymbolTheme() {
    }

    public static Style styleFor(char symbol) {
        return STYLES.getOrDefault(symbol, DEFAULT);
    }
}
