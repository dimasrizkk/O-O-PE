package com.nangorblast.map;

import com.nangorblast.common.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Map yang sudah dimuat: grid Tile 14 x 10 dan posisi titik spawn. */
public final class GameMap {
    public static final int WIDTH = 14;
    public static final int HEIGHT = 10;

    private final Tile[][] grid;
    private final Map<Character, List<Position>> markers;
    private final Position remoteDetonatorPosition;

    /** @param grid grid[y][x], y = baris, x = kolom */
    public GameMap(Tile[][] grid, Map<Character, List<Position>> markers) {
        this.grid = grid;
        Map<Character, List<Position>> copy = new HashMap<>();
        markers.forEach((symbol, positions) -> copy.put(symbol, List.copyOf(positions)));
        this.markers = Collections.unmodifiableMap(copy);
        this.remoteDetonatorPosition = placeRemoteDetonator();
    }

    public boolean isInside(Position p) {
        return p.isInside(WIDTH, HEIGHT);
    }

    public Tile getTile(Position p) {
        if (!isInside(p)) {
            throw new IndexOutOfBoundsException("Posisi di luar map: " + p);
        }
        return grid[p.y()][p.x()];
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

    // remote detonator ditaruh di D yang paling jauh dari spawn player,
    // jadi tiap load map posisinya pasti sama
    private Position placeRemoteDetonator() {
        List<Position> spawns = getMarkers('P');
        if (spawns.isEmpty()) {
            return null;
        }
        Position spawn = spawns.get(0);
        DestructibleBlock target = null;
        for (DestructibleBlock block : getTilesOfType(DestructibleBlock.class)) {
            if (target == null
                    || block.getPosition().manhattan(spawn) > target.getPosition().manhattan(spawn)) {
                target = block;
            }
        }
        if (target == null) {
            return null;
        }
        target.setHidesRemoteDetonator(true);
        return target.getPosition();
    }

    // null kalau map-nya ga punya destructible block sama sekali
    public Position getRemoteDetonatorPosition() {
        return remoteDetonatorPosition;
    }

    // dipake buat cek damage lava ke player (enemy ga kena lava)
    public boolean isLavaDangerous(Position p) {
        return isInside(p) && getTile(p) instanceof LavaTile lava && lava.isDangerous();
    }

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

    // semua lava dimajuin bareng tiap tick, jadi erupsinya pasti barengan (hasil asistensi 2)
    public void updateLava(double dtSeconds) {
        getTilesOfType(LavaTile.class).forEach(lava -> lava.advance(dtSeconds));
    }

    /** Restart (F00.4): semua block berdiri lagi dan semua Lava kembali ke DORMANT. */
    public void reset() {
        getTilesOfType(Block.class).forEach(Block::restore);
        getTilesOfType(LavaTile.class).forEach(LavaTile::reset);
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
