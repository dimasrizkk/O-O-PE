package model.map;

import model.Position;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapLoader {
    private static final String MARKER_SYMBOLS = "PEBX";

    public GameMap load(Path path) throws IOException, InvalidMapException {
        List<String> lines = new ArrayList<>(Files.readAllLines(path));
        while (!lines.isEmpty() && lines.get(lines.size() - 1).isBlank()) {
            lines.remove(lines.size() - 1);
        }
        if (lines.size() != GameMap.ROWS) {
            throw new InvalidMapException(
                    "Map harus " + GameMap.ROWS + " baris, ditemukan " + lines.size());
        }

        Tile[][] grid = new Tile[GameMap.ROWS][GameMap.COLS];
        Map<Character, List<Position>> markers = new HashMap<>();

        for (int r = 0; r < GameMap.ROWS; r++) {
            String line = lines.get(r);
            if (line.length() != GameMap.COLS) {
                throw new InvalidMapException("Baris " + (r + 1) + " harus " + GameMap.COLS
                        + " kolom, ditemukan " + line.length());
            }
            for (int c = 0; c < GameMap.COLS; c++) {
                char symbol = line.charAt(c);
                Position p = new Position(r, c);
                grid[r][c] = TileFactory.create(symbol, p);
                if (MARKER_SYMBOLS.indexOf(symbol) >= 0) {
                    markers.computeIfAbsent(symbol, k -> new ArrayList<>()).add(p);
                }
            }
        }
        return new GameMap(grid, markers);
    }
}
