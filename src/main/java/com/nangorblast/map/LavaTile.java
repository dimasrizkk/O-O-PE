package com.nangorblast.map;

import com.nangorblast.common.Position;
import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.lava.DormantPhase;
import com.nangorblast.map.lava.EruptingPhase;
import com.nangorblast.map.lava.LavaPhase;

/**
 * Lava Tile Red Mountain (F07.3.3). Selalu bisa diinjak, tetapi berbahaya
 * saat fase ERUPTING. Siklus fasenya memakai pola State (lihat {@link LavaPhase}).
 */
public class LavaTile extends Tile implements Tickable {
    private volatile LavaPhase phase = DormantPhase.INSTANCE;
    private volatile int eruptionCount = 0;
    private double elapsed = 0;

    public LavaTile(Position position) {
        super(position);
    }

    /**
     * Dipanggil thread Bomb &amp; Map loop tiap tick. Saat PAUSED loop tidak
     * berjalan, jadi siklus Lava ikut berhenti.
     */
    @Override
    public void update(double dtSeconds, GameContext ctx) {
        advance(dtSeconds);
    }

    /** Memajukan waktu siklus Lava sebanyak dtSeconds. */
    public synchronized void advance(double dtSeconds) {
        elapsed += dtSeconds;
        while (elapsed >= phase.duration()) {
            elapsed -= phase.duration();
            phase = phase.next();
            if (phase == EruptingPhase.INSTANCE) {
                eruptionCount++;
            }
        }
    }

    /** Dipanggil saat restart (F00.4): kembali ke kondisi awal. */
    public synchronized void reset() {
        phase = DormantPhase.INSTANCE;
        elapsed = 0;
        eruptionCount = 0;
    }

    public LavaState getState() { return phase.type(); }
    public boolean isDangerous() { return phase.isDangerous(); }

    /** Nomor erupsi saat ini. Dipakai supaya Player kena maksimal 1 damage per erupsi. */
    public int getEruptionCount() { return eruptionCount; }

    @Override public boolean isWalkable() { return true; }
    @Override public boolean blocksExplosion() { return false; }
    @Override public char getSymbol() { return phase.symbol(); }
}
