package com.nangorblast.enemy;

public interface BossEventListener {
    default void onPhaseChanged(Boss boss, int newPhase) {}
    default void onVulnerabilityChanged(Boss boss, boolean vulnerable) {}
    default void onBossDefeated(Boss boss) {}
}