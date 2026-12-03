package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.List;

public class SpinAttack implements AttackPattern {

    @Override
    public String getName() {
        return "Spin Attack";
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
        int radius = phase >= 2 ? 2 : 1;
        List<Position> targets = new ArrayList<>();

        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                Position p = new Position(bossPos.x() + dx, bossPos.y() + dy);
                if (p.isInside(GameMap.WIDTH, GameMap.HEIGHT)) {
                    targets.add(p);
                }
            }
        }
        return targets;
    }
}