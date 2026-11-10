package model.map;

import model.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameMap {
    public static final int ROWS = 10;
    public static final int COLS = 14;

    private final Tile[][] grid;
    private final Map<Character, List<Position>> markers;

    public GameMap(Tile[][] grid, Map<Character, List<Position>> markers) {
        this.grid = grid;
        Map<Character, List<Position>> copy = new HashMap<>();
        markers.forEach((symbol, positions) -> copy.put(symbol, List.copyOf(positions)));
        this.markers = Collections.unmodifiableMap(copy);
    }

    public boolean isInside(Position p) {
        return p.row() >= 0 && p.row() < ROWS && p.col() >= 0 && p.col() < COLS;
    }

    public Tile getTile(Position p) {
        if (!isInside(p)) {
            throw new IndexOutOfBoundsException("Posisi di luar map: " + p);
        }
        return grid[p.row()][p.col()];
    }

    public boolean isWalkable(Position p) {
        return isInside(p) && getTile(p).isWalkable();
    }

    public List<Position> getMarkers(char symbol) {
        return markers.getOrDefault(symbol, List.of());
    }

    public Position getPlayerSpawn() { return getMarkers('P').get(0); }
    public List<Position> getEnemySpawns() { return getMarkers('E'); }
    public Position getBossSpawn() { return getMarkers('B').get(0); }
    public Position getExit() { return getMarkers('X').get(0); }

    public <T extends Tile> List<T> getTilesOfType(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Tile[] row : grid) {
            for (Tile tile : row) {
                if (type.isInstance(tile)) {
                    result.add(type.cast(tile));
                }
            }
        }
        return result;
    }

    public String render() {
        StringBuilder sb = new StringBuilder();
        for (Tile[] row : grid) {
            for (Tile tile : row) {
                sb.append(tile.getSymbol());
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
