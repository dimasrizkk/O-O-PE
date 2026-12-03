package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ShadowBlinkSlashAttack implements AttackPattern {

    @Override
    public String getName() {
        return "Shadow Blink Cross Slash";
    }

    @Override
    public double getDuration(int phase) {
        return 1.0;
    }

    @Override
    public boolean canExecute(Position bossPos, List<Position> playerPositions, GameContext ctx) {
        return playerPositions != null && !playerPositions.isEmpty();
    }

    @Override
    public List<Position> computeTargetTiles(Position bossPos, Direction bossDir, List<Position> playerPositions, int phase, GameContext ctx) {
        Position anchor = (playerPositions != null && !playerPositions.isEmpty())
                ? playerPositions.get(0)
                : bossPos;

        Set<Position> targets = new LinkedHashSet<>();
        int range = phase >= 2 ? 3 : 2;

        // Tebasan tanda tambah (+)
        for (int step = 1; step <= range; step++) {
            for (Direction dir : Direction.values()) {
                Position p = anchor.translate(dir, step);
                if (p.isInside(GameMap.WIDTH, GameMap.HEIGHT)) {
                    targets.add(p);
                }
            }
        }
        targets.add(anchor);

        // Fase 2: tambah tebasan diagonal (X)
        if (phase >= 2) {
            int[][] diags = {{-1, -1}, {1, -1}, {-1, 1}, {1, 1}, {-2, -2}, {2, -2}, {-2, 2}, {2, 2}};
            for (int[] d : diags) {
                Position p = new Position(anchor.x() + d[0], anchor.y() + d[1]);
                if (p.isInside(GameMap.WIDTH, GameMap.HEIGHT)) {
                    targets.add(p);
                }
            }
        }
        targets.remove(bossPos);
        return new ArrayList<>(targets);
    }
}