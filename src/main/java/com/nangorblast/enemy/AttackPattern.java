package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;

import java.util.List;

public interface AttackPattern {
    String getName();
    double getDuration(int phase);
    boolean canExecute(Position bossPos, List<Position> playerPositions, GameContext ctx);
    List<Position> computeTargetTiles(Position bossPos, Direction bossDir, List<Position> playerPositions, int phase, GameContext ctx);
}