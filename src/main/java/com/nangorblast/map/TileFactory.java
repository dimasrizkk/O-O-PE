package com.nangorblast.map;

import com.nangorblast.common.Position;

/** Satu satunya tempat yang tahu karakter map apa menjadi objek Tile apa (Factory pattern). */
public final class TileFactory {
    private TileFactory() {
    }

    public static Tile create(char symbol, Position p) {
        return switch (symbol) {
            case '#' -> new IndestructibleBlock(p);
            case 'D' -> new DestructibleBlock(p);
            case 'H' -> new LavaTile(p);
            case 'X' -> new ExitTile(p);
            case '.', 'P', 'E', 'B' -> new FloorTile(p);
            default -> throw new InvalidMapException(
                    "Simbol '" + symbol + "' tidak dikenal di baris " + (p.y() + 1)
                    + ", kolom " + (p.x() + 1));
        };
    }
}
