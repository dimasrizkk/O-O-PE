package com.nangorblast.enemy;

import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.List;

public final class BossPhaseManager implements BossEventListener {
    private final GameMap map;
    private Boss activeBoss;
    private boolean secretBossSpawned = false;

    public BossPhaseManager(Hades initialBoss, GameMap map) {
        this.map = map;
        this.activeBoss = initialBoss;
        this.activeBoss.addBossEventListener(this);
    }

    // Munculkan DimasGanteng otomatis saat Hades dikalahkan
    @Override
    public void onBossDefeated(Boss boss) {
        if (boss instanceof Hades && !secretBossSpawned) {
            secretBossSpawned = true;
            Position spawn = map.getBossSpawn();
            DimasGanteng secretBoss = new DimasGanteng(spawn, map);
            secretBoss.addBossEventListener(this);
            this.activeBoss = secretBoss;
        }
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