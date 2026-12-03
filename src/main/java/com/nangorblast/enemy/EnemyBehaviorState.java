package com.nangorblast.enemy;

import com.nangorblast.engine.GameContext;

public interface EnemyBehaviorState {
    void enter(NormalEnemy enemy, GameContext ctx);
    void update(NormalEnemy enemy, double dtSeconds, GameContext ctx);
    String getStateName();
}