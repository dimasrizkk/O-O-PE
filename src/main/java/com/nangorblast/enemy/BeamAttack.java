package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class BeamAttack implements AttackPattern {

    @Override
    public String getName() {
        return "Beam Attack";
    }

    @Override
    public double getDuration(int phase) {
        return 1.0;
    }

    @Override
    public boolean canExecute(Position bossPos, List<Position> playerPositions, GameContext ctx) {
        return !playerPositions.isEmpty();
    }

    @Override
    public List<Position> computeTargetTiles(Position bossPos, Direction bossDir, List<Position> playerPositions, int phase, GameContext ctx) {
        Position targetPlayer = findNearest(bossPos, playerPositions);
        if (targetPlayer == null) {
            return List.of();
        }

        boolean horizontal = ThreadLocalRandom.current().nextBoolean();
        Set<Position> targets = new LinkedHashSet<>();

        if (horizontal) {
            addRow(targets, targetPlayer.y(), bossPos);
            if (phase >= 2) {
                int secondRow = (targetPlayer.y() + 1 < GameMap.HEIGHT - 1) ? targetPlayer.y() + 1 : targetPlayer.y() - 1;
                if (secondRow >= 1 && secondRow < GameMap.HEIGHT - 1) {
                    addRow(targets, secondRow, bossPos);
                }
            }
        } else {
            addColumn(targets, targetPlayer.x(), bossPos);
            if (phase >= 2) {
                int secondCol = (targetPlayer.x() + 1 < GameMap.WIDTH - 1) ? targetPlayer.x() + 1 : targetPlayer.x() - 1;
                if (secondCol >= 1 && secondCol < GameMap.WIDTH - 1) {
                    addColumn(targets, secondCol, bossPos);
                }
            }
        }

        return new ArrayList<>(targets);
    }

    private void addRow(Set<Position> targets, int row, Position bossPos) {
        for (int x = 1; x < GameMap.WIDTH - 1; x++) {
            Position p = new Position(x, row);
            if (!p.equals(bossPos)) {
                targets.add(p);
            }
        }
    }

    private void addColumn(Set<Position> targets, int col, Position bossPos) {
        for (int y = 1; y < GameMap.HEIGHT - 1; y++) {
            Position p = new Position(col, y);
            if (!p.equals(bossPos)) {
                targets.add(p);
            }
        }
    }

    private Position findNearest(Position origin, List<Position> players) {
        Position best = null;
        int minDist = Integer.MAX_VALUE;
        for (Position p : players) {
            int d = origin.manhattan(p);
            if (d < minDist) {
                minDist = d;
                best = p;
            }
        }
        return best;
    }
}