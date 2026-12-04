package com.nangorblast.enemy;

import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.List;

public final class BossPhaseManager implements BossEventListener {
    private final GameMap map;
    private final DifficultyStrategy difficulty;
    private Boss activeBoss;
    private boolean secretBossSpawned = false;

    public BossPhaseManager(Hades initialBoss, GameMap map) {
        this(initialBoss, map, DifficultyStrategy.Level.NORMAL);
    }

    public BossPhaseManager(Hades initialBoss, GameMap map, DifficultyStrategy difficulty) {
        this.map = map;
        this.difficulty = difficulty == null ? DifficultyStrategy.Level.NORMAL : difficulty;
        this.activeBoss = initialBoss;
        this.activeBoss.addBossEventListener(this);
        initialBoss.onHealthThresholdReached(() -> spawnDimas(initialBoss.getPosition()));
    }

    @Override
    public void onBossDefeated(Boss boss) {
        if (boss instanceof Hades && !secretBossSpawned) {
            spawnDimas(boss.getPosition());
        }
    }

    private void spawnDimas(Position pos) {
        if (secretBossSpawned) {
            return;
        }
        secretBossSpawned = true;
        Position spawn = (pos != null && map.isWalkable(pos)) ? pos : map.getBossSpawn();
        DimasGanteng secretBoss = new DimasGanteng(spawn, map, difficulty);
        secretBoss.addBossEventListener(this);
        this.activeBoss = secretBoss;
    }

    public void update(double dtSeconds, List<Position> playerPositions, GameContext ctx) {
        if (activeBoss != null && activeBoss.isAlive()) {
            activeBoss.setPlayerPositions(playerPositions);
            activeBoss.update(dtSeconds, ctx);
        }
    }

    public Boss getActiveBoss() {
        return activeBoss;
    }

    public boolean isSecretBossSpawned() {
        return secretBossSpawned;
    }

    public boolean isAllBossesDefeated() {
        return secretBossSpawned && activeBoss != null && !activeBoss.isAlive();
    }
}