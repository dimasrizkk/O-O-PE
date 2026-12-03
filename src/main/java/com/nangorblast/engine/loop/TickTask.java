package com.nangorblast.engine.loop;

import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;

import java.util.List;

/**
 * Template Method untuk task yang men-tick sekumpulan {@link Tickable}.
 * Urutan tetapnya ({@link #runFrame}): ambil world lock, panggil
 * {@code update(dt, ctx)} pada setiap target, lepas lock. Subclass hanya
 * menentukan target mana yang di-tick lewat {@link #targets}.
 *
 * @param <T> jenis objek yang di-tick
 */
public abstract class TickTask<T extends Tickable> implements FrameTask {

    @Override
    public final void runFrame(double dtSeconds, GameContext ctx) {
        ctx.withLock(() -> {
            for (T target : targets(ctx)) {
                target.update(dtSeconds, ctx);
            }
        });
    }

    /**
     * Objek yang di-tick pada frame ini. Dipanggil saat world lock dipegang.
     * Kembalikan list baru (salinan), karena {@code update} boleh menambah atau
     * menghapus entitas di {@link GameContext}.
     */
    protected abstract List<? extends T> targets(GameContext ctx);
}
