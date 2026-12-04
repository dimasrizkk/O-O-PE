package com.nangorblast.engine;

import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.common.Renderable;

import java.util.List;

/**
 * Salinan hanya-baca kondisi permainan untuk satu frame. Dibuat di bawah
 * world lock, lalu digambar renderer tanpa lock, sehingga render tidak
 * menahan thread lain.
 *
 * @param tiles simbol tile dasar, diindeks {@code tiles[y][x]}
 * @param items entitas di atas tile (player, enemy, bomb, explosion, ...)
 * @param taunts bubble chat taunting aktif di atas kepala NormalEnemy
 */
public record GameSnapshot(int width, int height, char[][] tiles, List<RenderItem> items,
                           Hud hud, List<TauntBubble> taunts) {

    public GameSnapshot(int width, int height, char[][] tiles, List<RenderItem> items, Hud hud) {
        this(width, height, tiles, items, hud, List.of());
    }

    public GameSnapshot {
        if (tiles.length != height) {
            throw new IllegalArgumentException("tiles harus " + height + " baris");
        }
        char[][] copy = new char[height][];
        for (int y = 0; y < height; y++) {
            if (tiles[y].length != width) {
                throw new IllegalArgumentException("baris " + y + " harus " + width + " kolom");
            }
            copy[y] = tiles[y].clone();
        }
        tiles = copy;
        items = List.copyOf(items);
        taunts = taunts == null ? List.of() : List.copyOf(taunts);
    }

    public char tileAt(int x, int y) {
        return tiles[y][x];
    }

    @Override
    public char[][] tiles() {
        char[][] copy = new char[height][];
        for (int y = 0; y < height; y++) {
            copy[y] = tiles[y].clone();
        }
        return copy;
    }

    /** Satu objek yang digambar di atas tile. */
    public record RenderItem(Position position, char symbol, RenderLayer layer) {

        public static RenderItem of(Renderable renderable) {
            return new RenderItem(renderable.getPosition(), renderable.getSymbol(), renderable.getLayer());
        }
    }

    /** Bubble chat taunting di atas kepala NormalEnemy. */
    public record TauntBubble(Position position, String text) {
    }

    /** Informasi yang ditampilkan di samping map. {@code bossStatus} boleh null. */
    public record Hud(int lives, int score, int remainingSeconds, String selectedBomb,
                      int activeBombs, int bombCapacity, int blastRange, String bossStatus,
                      boolean remoteUnlocked) {

        public Hud(int lives, int score, int remainingSeconds, String selectedBomb,
                   int activeBombs, int bombCapacity, int blastRange, String bossStatus) {
            this(lives, score, remainingSeconds, selectedBomb, activeBombs, bombCapacity, blastRange, bossStatus, false);
        }
    }
}