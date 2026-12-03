package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.List;

public class CheckerboardResonanceAttack implements AttackPattern {

    @Override
    public String getName() {
        return "Arena Parity Resonance";
    }

    @Override
    public double getDuration(int phase) {
        return 1.25;
    }

    @Override
    public boolean canExecute(Position bossPos, List<Position> playerPositions, GameContext ctx) {
        return true;
    }

    @Override
    public List<Position> computeTargetTiles(Position bossPos, Direction bossDir, List<Position> playerPositions, int phase, GameContext ctx) {
        int parity = (playerPositions != null && !playerPositions.isEmpty())
                ? (playerPositions.get(0).x() + playerPositions.get(0).y()) % 2
                : 0;

        List<Position> targets = new ArrayList<>();
        for (int y = 1; y < GameMap.HEIGHT - 1; y++) {
            for (int x = 1; x < GameMap.WIDTH - 1; x++) {
                Position p = new Position(x, y);
                if (p.equals(bossPos)) {
                    continue;
                }
                if ((x + y) % 2 == parity || (phase >= 2 && x % 4 == 0)) {
                    targets.add(p);
                }
            }
        }
        return targets;
    }
}