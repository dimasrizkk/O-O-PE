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
        boolean canChase = enemy.getArchetype() == EnemyArchetype.MAGMA_STALKER
                || enemy.getDifficulty().useSmartBfs();
        if (canChase && enemy.isPlayerWithinDetectionRange(players)) {
            enemy.changeState(enemy.getDifficulty().createChaseBehavior(), ctx);
            return;
        }

        enemy.moveAccumulator += enemy.getSpeed() * dtSeconds;
        if (enemy.moveAccumulator < 1.0) {
            return;
        }
        enemy.moveAccumulator -= 1.0;

        for (int attempt = 0; attempt < DIRECTIONS.length; attempt++) {
            Direction dir = DIRECTIONS[(dirIndex + attempt) % DIRECTIONS.length];
            Position next = enemy.getPosition().translate(dir);
            if (enemy.getMap() != null && enemy.getMap().isWalkable(next)) {
                enemy.setPosition(next);
                dirIndex = (dirIndex + attempt) % DIRECTIONS.length;
                return;
            }
        }
    }

    @Override
    public String getStateName() {
        return "PATROL";
    }
}