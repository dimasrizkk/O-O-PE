package com.nangorblast.map;

import com.nangorblast.common.Position;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Membaca file map teks menjadi {@link GameMap}. Hanya mengecek bentuk file. */
public class MapLoader {
    private static final String MARKER_SYMBOLS = "PEBX";

    public GameMap load(Path path) {
        List<String> lines;
        try {
            lines = new ArrayList<>(Files.readAllLines(path, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new InvalidMapException("File map tidak dapat dibaca: " + path, e);
        }
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) {
            lines.remove(lines.size() - 1);
        }
        if (lines.size() != GameMap.HEIGHT) {
            throw new InvalidMapException(
                    "Map harus " + GameMap.HEIGHT + " baris, ditemukan " + lines.size());
        }

        Tile[][] grid = new Tile[GameMap.HEIGHT][GameMap.WIDTH];
        Map<Character, List<Position>> markers = new HashMap<>();

        for (int y = 0; y < GameMap.HEIGHT; y++) {
            String line = lines.get(y).stripTrailing();
            if (line.length() != GameMap.WIDTH) {
                throw new InvalidMapException("Baris " + (y + 1) + " harus " + GameMap.WIDTH
                        + " kolom, ditemukan " + line.length());
            }
            for (int x = 0; x < GameMap.WIDTH; x++) {
                char symbol = line.charAt(x);
                Position p = new Position(x, y);
                grid[y][x] = TileFactory.create(symbol, p);
                if (MARKER_SYMBOLS.indexOf(symbol) >= 0) {
                    markers.computeIfAbsent(symbol, k -> new ArrayList<>()).add(p);
                }
            }
        }
        return new GameMap(grid, markers);
    }
}
