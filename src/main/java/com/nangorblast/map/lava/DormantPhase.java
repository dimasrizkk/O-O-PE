package com.nangorblast.map.lava;

import com.nangorblast.map.LavaState;

public final class DormantPhase implements LavaPhase {
    public static final DormantPhase INSTANCE = new DormantPhase();
    public static final double DURATION = 3.0;

    private DormantPhase() {
    }

    @Override public LavaState type() { return LavaState.DORMANT; }
    @Override public double duration() { return DURATION; }
    @Override public LavaPhase next() { return WarningPhase.INSTANCE; }
    @Override public char symbol() { return 'H'; }
    @Override public boolean isDangerous() { return false; }
}
