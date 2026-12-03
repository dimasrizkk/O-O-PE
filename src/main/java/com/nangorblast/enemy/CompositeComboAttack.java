package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CompositeComboAttack implements AttackPattern {
    private final String comboName;
    private final List<AttackPattern> subPatterns;

    public CompositeComboAttack(String comboName, List<AttackPattern> subPatterns) {
        this.comboName = comboName;
        this.subPatterns = List.copyOf(subPatterns);
    }

    public boolean containsPattern(Class<? extends AttackPattern> patternClass) {
        return subPatterns.stream().anyMatch(patternClass::isInstance);
    }

    @Override
    public String getName() {
        return comboName;
    }

    @Override
    public double getDuration(int phase) {
        return subPatterns.stream()
                .mapToDouble(p -> p.getDuration(phase))
                .max()
                .orElse(1.0);
    }

    @Override
    public boolean canExecute(Position bossPos, List<Position> playerPositions, GameContext ctx) {
        return subPatterns.stream().allMatch(p -> p.canExecute(bossPos, playerPositions, ctx));
    }

    @Override
    public List<Position> computeTargetTiles(Position bossPos, Direction bossDir, List<Position> playerPositions, int phase, GameContext ctx) {
        Set<Position> combined = new LinkedHashSet<>();
        for (AttackPattern pattern : subPatterns) {
            combined.addAll(pattern.computeTargetTiles(bossPos, bossDir, playerPositions, phase, ctx));
        }
        return new ArrayList<>(combined);
    }
}