package com.nangorblast.enemy;

import com.nangorblast.common.Position;
import com.nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.List;

public class Hades extends Boss {
    public static final int HADES_MAX_HEALTH = 8;
    public static final int HADES_SCORE = 500;
    public static final double HADES_SPEED = 0.0;

    private final List<AttackPattern> patterns;
    private final List<Runnable> thresholdCallbacks = new ArrayList<>();
    private boolean thresholdTriggered = false;

    public Hades(Position spawnPosition, GameMap map) {
        super(spawnPosition, HADES_MAX_HEALTH, HADES_SPEED, HADES_SCORE, map);
        this.patterns = List.of(
                new HeavyPunchAttack(),
                new SpinAttack(),
                new BeamAttack(),
                new GroundSlamAttack()
        );
    }

    public void onHealthThresholdReached(Runnable callback) {
        if (callback != null) {
            thresholdCallbacks.add(callback);
        }
    }

    @Override
    public void takeDamage(int amount) {
        super.takeDamage(amount);
        // Begitu darah Hades <= 2 (atau langsung 0 karena Pumped Bomb), matikan Hades & ganti ke DimasGanteng
        if (!thresholdTriggered && this.health <= 2) {
            thresholdTriggered = true;
            this.health = 0;
            this.active = false;
            this.vulnerable = false;
            this.lockedTargetTiles = List.of();
            for (Runnable r : thresholdCallbacks) {
                r.run();
            }
        }
    }

    @Override
    public void reset() {
        super.reset();
        this.thresholdTriggered = false;
    }

    @Override
    protected List<AttackPattern> getAvailablePatterns() {
        return patterns;
    }

    @Override
    protected boolean triggersVulnerability(AttackPattern pattern) {
        return pattern instanceof HeavyPunchAttack || pattern instanceof SpinAttack;
    }
}