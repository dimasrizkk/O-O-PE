package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;

import java.util.List;

public class WarningState implements BossLifecycleState {
    public static final double WARNING_DURATION_SECONDS = 1.0;

    private double remainingTime = WARNING_DURATION_SECONDS;

    @Override
    public void enter(Boss boss, GameContext ctx) {
        remainingTime = (boss instanceof DimasGanteng dimas)
                ? dimas.getDifficulty().dimasWarningSeconds()
                : WARNING_DURATION_SECONDS;
        boss.updateFacingDirectionTowardNearestPlayer();
        AttackPattern pattern = boss.selectNextAttackPattern(ctx);

        // Teleportasi boss ke tile walkable di dekat player jika memakai ShadowBlink
        List<Position> players = boss.getPlayerPositions();
        if (hasShadowBlink(pattern) && players != null && !players.isEmpty() && boss.getMap() != null) {
            teleportNearPlayer(boss, players.get(0));
        }
        boss.lockTargetsForCurrentPattern(ctx);
    }

    @Override
    public void update(Boss boss, double dtSeconds, GameContext ctx) {
        remainingTime -= dtSeconds;
        if (remainingTime <= 0.0) {
            boss.changeState(new AttackingState(), ctx);
        }
    }

    private boolean hasShadowBlink(AttackPattern pattern) {
        if (pattern == null) {
            return false;
        }
        if (pattern instanceof ShadowBlinkSlashAttack) {
            return true;
        }
        String patternName = pattern.getName();
        return patternName != null && patternName.toLowerCase().contains("blink");
    }

    private void teleportNearPlayer(Boss boss, Position targetPlayer) {
        for (Direction dir : Direction.values()) {
            Position candidate = targetPlayer.translate(dir);
            if (boss.getMap().isWalkable(candidate) && !candidate.equals(targetPlayer)) {
                boss.setPosition(candidate);
                boss.updateFacingDirectionTowardNearestPlayer();
                return;
            }
        }
    }

    @Override
    public String getStateName() {
        return "WARNING";
    }
}