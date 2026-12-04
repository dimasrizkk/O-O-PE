package com.nangorblast.enemy;

import com.nangorblast.engine.GameContext;

import java.util.List;

public class CooldownState implements BossLifecycleState {
    public static final double DEFAULT_COOLDOWN_SECONDS = 5.0;
    public static final double VULNERABLE_WINDOW_SECONDS = 4.0;

    private final double durationSeconds;
    private final boolean grantVulnerabilityOnEnter;
    private double remainingTime;

    public CooldownState() {
        this(DEFAULT_COOLDOWN_SECONDS, false);
    }

    public CooldownState(double durationSeconds) {
        this(durationSeconds, false);
    }

    public CooldownState(double durationSeconds, boolean grantVulnerabilityOnEnter) {
        this.durationSeconds = durationSeconds;
        this.grantVulnerabilityOnEnter = grantVulnerabilityOnEnter;
        this.remainingTime = durationSeconds;
    }

    @Override
    public void enter(Boss boss, GameContext ctx) {
        this.remainingTime = durationSeconds;
        boss.lockedTargetTiles = List.of();
        if (grantVulnerabilityOnEnter) {
            double vulnWindow = (boss instanceof DimasGanteng dimas)
                    ? dimas.getDifficulty().dimasVulnerableSeconds()
                    : VULNERABLE_WINDOW_SECONDS;
            boss.activateVulnerability(vulnWindow);
        }
    }

    @Override
    public void update(Boss boss, double dtSeconds, GameContext ctx) {
        remainingTime -= dtSeconds;
        if (remainingTime <= 0.0) {
            boss.changeState(new WarningState(), ctx);
        }
    }

    @Override
    public String getStateName() {
        return "COOLDOWN";
    }
}