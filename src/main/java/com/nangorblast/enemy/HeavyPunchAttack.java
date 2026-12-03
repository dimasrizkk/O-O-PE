package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class HeavyPunchAttack implements AttackPattern {

    @Override
    public String getName() {
        return "Heavy Punch";
    }

    @Override
    public double getDuration(int phase) {
        return 1.0;
    }

    @Override
    public boolean canExecute(Position bossPos, List<Position> playerPositions, GameContext ctx) {
        return true;
    }

    @Override
    public List<Position> computeTargetTiles(Position bossPos, Direction bossDir, List<Position> playerPositions, int phase, GameContext ctx) {
        Set<Position> targets = new LinkedHashSet<>();
        Position lastReachable = null;

        for (int step = 1; step <= 3; step++) {
            Position candidate = bossPos.translate(bossDir, step);
            if (!candidate.isInside(GameMap.WIDTH, GameMap.HEIGHT)) {
                break;
            }
            targets.add(candidate);
            lastReachable = candidate;
        }

        if (phase >= 2 && lastReachable != null) {
            Direction[] perpendiculars = (bossDir == Direction.UP || bossDir == Direction.DOWN)
                    ? new Direction[]{Direction.LEFT, Direction.RIGHT}
                    : new Direction[]{Direction.UP, Direction.DOWN};

            for (Direction perp : perpendiculars) {
                Position wing = lastReachable.translate(perp);
                if (wing.isInside(GameMap.WIDTH, GameMap.HEIGHT)) {
                    targets.add(wing);
                }
            }
        }

        return new ArrayList<>(targets);
    }
}