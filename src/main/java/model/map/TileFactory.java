package model.map;

import model.Position;

public final class TileFactory {
    private TileFactory() {
    }

    public static Tile create(char symbol, Position p) throws InvalidMapException {
        return switch (symbol) {
            case '#' -> new IndestructibleBlock(p);
            case 'D' -> new DestructibleBlock(p);
            case 'H' -> new LavaTile(p);
            case 'X' -> new ExitTile(p);
            case '.', 'P', 'E', 'B' -> new FloorTile(p);
            default -> throw new InvalidMapException(
                    "Simbol '" + symbol + "' tidak dikenal di baris " + (p.row() + 1)
                    + ", kolom " + (p.col() + 1));
        };
    }
}
