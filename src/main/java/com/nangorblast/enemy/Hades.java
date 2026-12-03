package com.nangorblast.enemy;

import com.nangorblast.common.Position;
import com.nangorblast.map.GameMap;

import java.util.List;

public class Hades extends Boss {
    public static final int HADES_MAX_HEALTH = 8;
    public static final int HADES_SCORE = 500;
    public static final double HADES_SPEED = 0.0;

    private final List<AttackPattern> patterns;

    public Hades(Position spawnPosition, GameMap map) {
        super(spawnPosition, HADES_MAX_HEALTH, HADES_SPEED, HADES_SCORE, map);
        this.patterns = List.of(
                new HeavyPunchAttack(),
                new SpinAttack(),
                new BeamAttack(),
                new GroundSlamAttack()
        );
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