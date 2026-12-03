package com.nangorblast.enemy;

import com.nangorblast.engine.GameContext;

public class CooldownState implements BossLifecycleState {
    public static final double DEFAULT_COOLDOWN_SECONDS = 5.0;
    public static final double VULNERABLE_WINDOW_SECONDS = 4.0;

    private final double initialDuration;
    private final boolean grantVulnerabilityOnEnter;

    public CooldownState() {
        this(DEFAULT_COOLDOWN_SECONDS, false);
    }

    public CooldownState(double durationSeconds, boolean grantVulnerabilityOnEnter) {
        this.initialDuration = durationSeconds;
        this.grantVulnerabilityOnEnter = grantVulnerabilityOnEnter;
    }

    @Override
    public void enter(Boss boss, GameContext ctx) {
        boss.setAttackCooldown(initialDuration);
        boss.setLockedTargetTiles(java.util.List.of());
        if (grantVulnerabilityOnEnter) {
            boss.activateVulnerability(VULNERABLE_WINDOW_SECONDS);
        } else {
            boss.clearVulnerability();
        }
    }

    @Override
    public void update(Boss boss, double dtSeconds, GameContext ctx) {
        double remaining = boss.getAttackCooldown() - dtSeconds;
        boss.setAttackCooldown(Math.max(0.0, remaining));
        if (remaining <= 0.0) {
            boss.changeState(new WarningState(), ctx);
        }
    }

    @Override
    public String getStateName() {
        return "COOLDOWN";
    }
}