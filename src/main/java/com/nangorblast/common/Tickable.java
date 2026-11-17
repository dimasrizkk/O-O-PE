package com.nangorblast.common;

import com.nangorblast.engine.GameContext;

/**
 * Objek yang diperbarui setiap tick oleh salah satu game loop
 * (EnemyLoop atau BombMapLoop). Contoh: Enemy, Bomb, Explosion, LavaTile.
 *
 * <p>Dipanggil saat thread loop sudah memegang {@link GameContext#getWorldLock()},
 * jadi implementasi tidak perlu melakukan locking sendiri.
 */
public interface Tickable {

    /**
     * @param dtSeconds waktu permainan yang berlalu sejak tick sebelumnya (detik);
     *                  bernilai 0 selama PAUSED karena loop tidak berjalan
     * @param ctx       state permainan bersama
     */
    void update(double dtSeconds, GameContext ctx);
}
