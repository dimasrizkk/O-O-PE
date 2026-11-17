package com.nangorblast.engine;

import com.nangorblast.exception.GameInitException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * SEMENTARA: membaca file map mentah menjadi {@link GameSnapshot} untuk
 * menguji renderer sebelum MapLoader dan entitas dari tim tersedia.
 * Akan diganti GameInitializer + MapLoader (F00.2, F00.3).
 */
public final class StaticMapPreview {

    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;

    private StaticMapPreview() {
    }

    /**
     * @throws GameInitException jika file tidak terbaca atau ukurannya bukan 14 x 10
     */
    public static GameSnapshot load(Path file, GameSnapshot.Hud hud) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new GameInitException("Map tidak dapat dibaca: " + file, e);
        }
        lines = lines.stream().map(String::stripTrailing).filter(line -> !line.isEmpty()).toList();

        if (lines.size() != HEIGHT) {
            throw new GameInitException("Map harus " + HEIGHT + " baris, ditemukan " + lines.size());
        }
        char[][] tiles = new char[HEIGHT][];
        for (int y = 0; y < HEIGHT; y++) {
            String line = lines.get(y);
            if (line.length() != WIDTH) {
                throw new GameInitException("Baris " + (y + 1) + " map harus " + WIDTH
                        + " kolom, ditemukan " + line.length());
            }
            tiles[y] = line.toCharArray();
        }
        return new GameSnapshot(WIDTH, HEIGHT, tiles, List.of(), hud);
    }
}
