package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.List;

public class GroundSlamAttack implements AttackPattern {

    @Override
    public String getName() {
        return "Ground Slam";
    }

    @Override
    public double getDuration(int phase) {
        return 1.5;
    }

    @Override
    public boolean canExecute(Position bossPos, List<Position> playerPositions, GameContext ctx) {
        return true;
    }

    @Override
    public List<Position> computeTargetTiles(Position bossPos, Direction bossDir, List<Position> playerPositions, int phase, GameContext ctx) {
        int forwardLength = phase >= 2 ? 4 : 3;
        List<Position> targets = new ArrayList<>();

        Direction perp = (bossDir == Direction.UP || bossDir == Direction.DOWN)
                ? Direction.RIGHT
                : Direction.DOWN;

        for (int step = 1; step <= forwardLength; step++) {
            Position center = bossPos.translate(bossDir, step);
            for (int side = -1; side <= 1; side++) {
                Position p = new Position(
                        center.x() + perp.dx() * side,
                        center.y() + perp.dy() * side
                );
                if (p.isInside(GameMap.WIDTH, GameMap.HEIGHT)) {
                    targets.add(p);
                }
            }
        }
        return targets;
    }
}