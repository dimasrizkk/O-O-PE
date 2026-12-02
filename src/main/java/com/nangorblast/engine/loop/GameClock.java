package com.nangorblast.engine.loop;

import java.util.function.LongSupplier;

/**
 * Sumber waktu permainan. Semua yang bergantung waktu (timer, bomb, lava,
 * enemy) memakai {@code dt} dari sini, bukan jam dinding, sehingga saat
 * dibekukan (PAUSED, F09.5) semuanya ikut berhenti.
 *
 * <p>Hanya dipakai oleh thread game-loop.
 */
public class GameClock {

    /** Batas dt satu frame, supaya lag (misal jendela digeser) tidak melompatkan waktu permainan. */
    public static final double MAX_DELTA_SECONDS = 0.25;

    private final LongSupplier nanoTime;
    private long lastNanos;
    private boolean frozen;

    public GameClock() {
        this(System::nanoTime);
    }

    /** @param nanoTime sumber waktu dalam nanodetik (bisa diganti saat unit test) */
    public GameClock(LongSupplier nanoTime) {
        this.nanoTime = nanoTime;
        this.lastNanos = nanoTime.getAsLong();
    }

    /** Waktu permainan (detik) sejak pemanggilan sebelumnya; 0 jika sedang dibekukan. */
    public double delta() {
        if (frozen) {
            return 0;
        }
        long now = nanoTime.getAsLong();
        double dt = (now - lastNanos) / 1_000_000_000.0;
        lastNanos = now;
        return Math.min(Math.max(dt, 0), MAX_DELTA_SECONDS);
    }

    /** Membekukan waktu permainan (pause). */
    public void freeze() {
        frozen = true;
    }

    /** Melanjutkan waktu; lamanya pause tidak dihitung. */
    public void unfreeze() {
        if (frozen) {
            frozen = false;
            lastNanos = nanoTime.getAsLong();
        }
    }

    public boolean isFrozen() {
        return frozen;
    }
}
