package com.nangorblast.map;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/** Mengecek isi map: jumlah titik spawn dan jalur yang bisa dicapai Player (F00.3). */
public class MapValidator {
    public static final int REQUIRED_ENEMIES = 5;

    public void validate(GameMap map) {
        List<String> errors = new ArrayList<>();

        checkCount(map, 'P', 1, "spawn Player", errors);
        checkCount(map, 'E', REQUIRED_ENEMIES, "spawn Normal Enemy", errors);
        checkCount(map, 'B', 1, "spawn Boss", errors);
        checkCount(map, 'X', 1, "pintu keluar", errors);

        if (errors.isEmpty()) {
            Set<Position> reachable = reachableFrom(map, map.getPlayerSpawn());
            checkReachable(map.getBossSpawn(), "Boss", reachable, errors);
            checkReachable(map.getExit(), "pintu keluar", reachable, errors);
            for (Position enemy : map.getEnemySpawns()) {
                checkReachable(enemy, "Normal Enemy", reachable, errors);
            }
        }

        if (!errors.isEmpty()) {
            throw new InvalidMapException(String.join("; ", errors));
        }
    }

    private void checkCount(GameMap map, char symbol, int expected, String name, List<String> errors) {
        int found = map.getMarkers(symbol).size();
        if (found != expected) {
            errors.add("Jumlah " + name + " harus " + expected + ", ditemukan " + found);
        }
    }

    private void checkReachable(Position target, String name, Set<Position> reachable, List<String> errors) {
        if (!reachable.contains(target)) {
            errors.add(name + " di baris " + (target.y() + 1) + ", kolom " + (target.x() + 1)
                    + " tidak bisa dicapai Player");
        }
    }

    /** BFS dari posisi awal. Destructible Block dianggap bisa dilewati karena bisa dibom. */
    private Set<Position> reachableFrom(GameMap map, Position start) {
        Set<Position> visited = new HashSet<>();
        Queue<Position> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            for (Direction d : Direction.values()) {
                Position next = current.translate(d);
                if (map.isInside(next) && !visited.contains(next) && isPassable(map.getTile(next))) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    private boolean isPassable(Tile tile) {
        return tile.isWalkable() || (tile instanceof Block block && block.isDestructible());
    }
}
