package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;

import java.util.List;

public class PatrolState implements EnemyBehaviorState {
    private static final Direction[] DIRECTIONS = Direction.values();
    private int dirIndex = 0;

    @Override
    public void enter(NormalEnemy enemy, GameContext ctx) {
        // Mempertahankan arah patroli terakhir atau mencari arah yang terbuka
    }

    @Override
    public void update(NormalEnemy enemy, double dtSeconds, GameContext ctx) {
        List<Position> players = enemy.getPlayerPositions();
        if (enemy.getArchetype() == EnemyArchetype.MAGMA_STALKER && enemy.isPlayerWithinDetectionRange(players)) {
            enemy.changeState(new ChaseState(), ctx);
            return;
        }

        enemy.moveAccumulator += enemy.getSpeed() * dtSeconds;
        if (enemy.moveAccumulator < 1.0) {
            return;
        }
        enemy.moveAccumulator -= 1.0;

        if (!enemy.tryStep(DIRECTIONS[dirIndex], enemy.getMap())) {
            dirIndex = (dirIndex + 1) % DIRECTIONS.length;
            for (int i = 0; i < DIRECTIONS.length; i++) {
                Direction candidate = DIRECTIONS[(dirIndex + i) % DIRECTIONS.length];
                if (enemy.tryStep(candidate, enemy.getMap())) {
                    dirIndex = (dirIndex + i) % DIRECTIONS.length;
                    break;
                }
            }
        }
    }

    @Override
    public String getStateName() {
        return "PATROL";
    }
}