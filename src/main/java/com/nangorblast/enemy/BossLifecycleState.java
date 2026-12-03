package com.nangorblast.enemy;

import com.nangorblast.engine.GameContext;

public interface BossLifecycleState {
    void enter(Boss boss, GameContext ctx);
    void update(Boss boss, double dtSeconds, GameContext ctx);
    String getStateName();
}