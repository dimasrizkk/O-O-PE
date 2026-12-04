package com.nangorblast.enemy;

import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class DimasGanteng extends Boss {
    private static final Logger log = LoggerFactory.getLogger(DimasGanteng.class);
    public static final int DIMAS_MAX_HEALTH = 4;
    public static final int DIMAS_SCORE = 1000;

    private final DifficultyStrategy difficulty;
    private final List<AttackPattern> phase1Patterns;
    private final List<AttackPattern> phase2Patterns;
    private boolean initialSurgeDone = false;
    private boolean secondWindUsed = false;

    public DimasGanteng(Position spawnPosition, GameMap map) {
        this(spawnPosition, map, DifficultyStrategy.Level.NORMAL);
    }

    public DimasGanteng(Position spawnPosition, GameMap map, DifficultyStrategy difficulty) {
        // Mulai dari 2 HP, lalu di awal langsung +2 menjadi 4 HP
        super(spawnPosition, DIMAS_MAX_HEALTH, 0.0, DIMAS_SCORE, map);
        this.health = 2;
        this.difficulty = difficulty == null ? DifficultyStrategy.Level.NORMAL : difficulty;
        this.lifecycleState = new CooldownState(1.5, false);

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
    public void update(double dtSeconds, GameContext ctx) {
        // Awalan hanya sekali: menambah darah +2 sehingga menjadi 4 HP
        if (!initialSurgeDone && isAlive()) {
            initialSurgeDone = true;
            this.health = Math.min(DIMAS_MAX_HEALTH, this.health + 2);
            log.info("DimasGanteng mengaktifkan Overpower Surge! HP menjadi {}/{}", health, maxHealth);
        }
        super.update(dtSeconds, ctx);
    }

    @Override
    public void takeDamage(int amount) {
        if (!isAlive() || !vulnerable || amount <= 0) {
            return;
        }
        int projected = this.health - amount;
        // Jika belum pernah Second Wind dan damage membuat HP <= 1, tahan di 1 lalu heal jadi 2
        if (!secondWindUsed && projected <= 1) {
            secondWindUsed = true;
            this.health = 2;
            this.currentPhase = 2;
            log.info("DimasGanteng tersisa 1 HP -> Second Wind aktif! HP pulih menjadi 2 & masuk FASE 2!");
            return;
        }
        super.takeDamage(amount);
    }

    public DifficultyStrategy getDifficulty() {
        return difficulty;
    }

    @Override
    protected List<AttackPattern> getAvailablePatterns() {
        return getCurrentPhase() >= 2 ? phase2Patterns : phase1Patterns;
    }

    @Override
    protected boolean triggersVulnerability(AttackPattern pattern) {
        return pattern instanceof ShadowBlinkSlashAttack || pattern instanceof CompositeComboAttack;
    }

    @Override
    protected char getBaseSymbol() {
        return 'D';
    }
}