package com.nangorblast.map.lava;

import com.nangorblast.map.LavaState;

public final class EruptingPhase implements LavaPhase {
    public static final EruptingPhase INSTANCE = new EruptingPhase();
    // durasi erupsi dibebasin asisten, 1 detik aja biar masih sempet kabur pas warning
    public static final double DURATION = 1.0;

    private EruptingPhase() {
    }

    @Override public LavaState type() { return LavaState.ERUPTING; }
    @Override public double duration() { return DURATION; }
    @Override public LavaPhase next() { return DormantPhase.INSTANCE; }
    @Override public char symbol() { return '^'; }
    @Override public boolean isDangerous() { return true; }
}
