package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class BfsHeatSeekerAttack implements AttackPattern {

    @Override
    public String getName() {
        return "BFS Heat-Seeker Wave";
    }

    @Override
    public double getDuration(int phase) {
        return phase >= 2 ? 0.85 : 1.1;
    }

    @Override
    public boolean canExecute(Position bossPos, List<Position> playerPositions, GameContext ctx) {
        return playerPositions != null && !playerPositions.isEmpty();
    }

    @Override
    public List<Position> computeTargetTiles(Position bossPos, Direction bossDir, List<Position> playerPositions, int phase, GameContext ctx) {
        if (playerPositions == null || playerPositions.isEmpty()) {
            return List.of();
        }
        Position target = playerPositions.get(0);
        List<Position> path = findShortestPath(bossPos, target);
        Set<Position> result = new LinkedHashSet<>(path);

        // Fase 2: kepung 4 arah di sekitar titik target
        if (phase >= 2) {
            for (Direction d : Direction.values()) {
                Position flank = target.translate(d, 1);
                if (flank.isInside(GameMap.WIDTH, GameMap.HEIGHT)) {
                    result.add(flank);
                }
            }
        }
        result.remove(bossPos);
        return new ArrayList<>(result);
    }

    private List<Position> findShortestPath(Position start, Position goal) {
        Queue<Position> queue = new ArrayDeque<>();
        Map<Position, Position> parent = new HashMap<>();
        queue.add(start);
        parent.put(start, null);

        while (!queue.isEmpty()) {
            Position curr = queue.poll();
            if (curr.equals(goal)) {
                break;
            }
            for (Direction dir : Direction.values()) {
                Position next = curr.translate(dir, 1);
                if (!next.isInside(GameMap.WIDTH, GameMap.HEIGHT) || parent.containsKey(next)) {
                    continue;
                }
                parent.put(next, curr);
                queue.add(next);
            }
        }

        List<Position> path = new ArrayList<>();
        Position step = parent.containsKey(goal) ? goal : null;
        while (step != null) {
            path.add(step);
            step = parent.get(step);
        }
        Collections.reverse(path);
        return path;
    }
}