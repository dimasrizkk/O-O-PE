package com.nangorblast.enemy;

import com.nangorblast.engine.GameContext;

public class AttackingState implements BossLifecycleState {
    private double remainingTime;

    @Override
    public void enter(Boss boss, GameContext ctx) {
        AttackPattern pattern = boss.getAttackPattern();
        this.remainingTime = pattern != null ? pattern.getDuration(boss.getCurrentPhase()) : 1.0;
    }

    @Override
    public void update(Boss boss, double dtSeconds, GameContext ctx) {
        remainingTime -= dtSeconds;
        if (remainingTime <= 0.0) {
            AttackPattern finishedPattern = boss.getAttackPattern();
            boolean shouldBeVulnerable = finishedPattern != null && boss.triggersVulnerability(finishedPattern);
            double cooldownSeconds = (boss instanceof DimasGanteng dimas)
                    ? dimas.getDifficulty().dimasCooldownSeconds()
                    : CooldownState.DEFAULT_COOLDOWN_SECONDS;
            boss.changeState(new CooldownState(cooldownSeconds, shouldBeVulnerable), ctx);
        }
    }

    @Override
    public String getStateName() {
        return "ATTACKING";
    }
}