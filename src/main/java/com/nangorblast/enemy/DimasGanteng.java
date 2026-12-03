package com.nangorblast.enemy;

import com.nangorblast.common.Position;
import com.nangorblast.map.GameMap;

import java.util.List;

public class DimasGanteng extends Boss {
    public static final int DIMAS_MAX_HEALTH = 10;
    public static final int DIMAS_SCORE = 1000;

    private final List<AttackPattern> phase1Patterns;
    private final List<AttackPattern> phase2Patterns;

    public DimasGanteng(Position spawnPosition, GameMap map) {
        super(spawnPosition, DIMAS_MAX_HEALTH, 0.0, DIMAS_SCORE, map);

        // Inisialisasi 4 jurus DimasGanteng
        AttackPattern heatSeeker = new BfsHeatSeekerAttack();
        AttackPattern shadowSlash = new ShadowBlinkSlashAttack();
        AttackPattern resonance = new CheckerboardResonanceAttack();
        AttackPattern ultimateCombo = new CompositeComboAttack(
                "Dimas Ultimate: Blink + Heat-Seeker",
                List.of(shadowSlash, heatSeeker)
        );

        this.phase1Patterns = List.of(heatSeeker, shadowSlash, resonance);
        this.phase2Patterns = List.of(heatSeeker, shadowSlash, resonance, ultimateCombo);
    }

    @Override
    protected List<AttackPattern> getAvailablePatterns() {
        return getCurrentPhase() >= 2 ? phase2Patterns : phase1Patterns;
    }

    // Vulnerable setelah Shadow Slash atau Ultimate Combo
    @Override
    protected boolean triggersVulnerability(AttackPattern pattern) {
        return pattern instanceof ShadowBlinkSlashAttack || pattern instanceof CompositeComboAttack;
    }

    @Override
    protected char getBaseSymbol() {
        return 'D';
    }
}