package com.nangorblast.map.lava;

import com.nangorblast.map.LavaState;

public final class EruptingPhase implements LavaPhase {
    public static final EruptingPhase INSTANCE = new EruptingPhase();
    /** Spek tidak menyebut durasi erupsi. Sementara 1 detik, menunggu jawaban QnA asisten. */
    public static final double DURATION = 1.0;

    private EruptingPhase() {
    }

    @Override public LavaState type() { return LavaState.ERUPTING; }
    @Override public double duration() { return DURATION; }
    @Override public LavaPhase next() { return DormantPhase.INSTANCE; }
    @Override public char symbol() { return '^'; }
    @Override public boolean isDangerous() { return true; }
}
