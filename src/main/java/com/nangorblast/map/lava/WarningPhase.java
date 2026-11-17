package com.nangorblast.map.lava;

import com.nangorblast.map.LavaState;

public final class WarningPhase implements LavaPhase {
    public static final WarningPhase INSTANCE = new WarningPhase();
    public static final double DURATION = 1.0;

    private WarningPhase() {
    }

    @Override public LavaState type() { return LavaState.WARNING; }
    @Override public double duration() { return DURATION; }
    @Override public LavaPhase next() { return EruptingPhase.INSTANCE; }
    @Override public char symbol() { return '!'; }
    @Override public boolean isDangerous() { return false; }
}
