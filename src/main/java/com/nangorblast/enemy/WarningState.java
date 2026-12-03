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
        remainingTime = WARNING_DURATION_SECONDS;
        boss.updateFacingDirectionTowardNearestPlayer();
        AttackPattern pattern = boss.selectNextAttackPattern(ctx);

        // Teleportasi boss ke tile walkable di dekat player jika memakai ShadowBlink
        List<Position> players = boss.getPlayerPositions();
        if (hasShadowBlink(pattern) && players != null && !players.isEmpty() && boss.getMap() != null) {
            Position targetPlayer = players.get(0);
            for (Direction dir : Direction.values()) {
                Position blinkSpot = targetPlayer.translate(dir, 1);
                if (boss.getMap().isWalkable(blinkSpot)) {
                    boss.teleportTo(blinkSpot);
                    break;
                }
            }
        }

        List<Position> targets = pattern.computeTargetTiles(
                boss.getPosition(),
                boss.getDirection(),
                boss.getPlayerPositions(),
                boss.getCurrentPhase(),
                ctx
        );
        boss.setLockedTargetTiles(targets);
    }

    private boolean hasShadowBlink(AttackPattern pattern) {
        if (pattern instanceof ShadowBlinkSlashAttack) {
            return true;
        }
        if (pattern instanceof CompositeComboAttack combo) {
            return combo.containsPattern(ShadowBlinkSlashAttack.class);
        }
        return false;
    }

    @Override
    public void update(Boss boss, double dtSeconds, GameContext ctx) {
        remainingTime -= dtSeconds;
        if (remainingTime <= 0.0) {
            boss.changeState(new AttackingState(), ctx);
        }
    }

    @Override
    public String getStateName() {
        return "WARNING";
    }
}