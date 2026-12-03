package com.nangorblast.engine.loop;

import com.nangorblast.engine.GameContext;

/**
 * Satu cabang paralel dalam satu frame pada flowchart F09.3: Enemy,
 * Player Action, atau Bomb &amp; Map. {@link GameLoop} menjalankan semua
 * cabang bersamaan, lalu menunggu semuanya selesai sebelum mencetak map.
 */
public interface FrameTask {

    /** Nama thread tempat task ini selalu dijalankan, misal {@code enemy-loop} (terlihat di log). */
    String threadName();

    /**
     * Memproses satu frame.
     *
     * @param dtSeconds waktu permainan sejak frame sebelumnya (detik)
     * @param ctx       state permainan bersama
     */
    void runFrame(double dtSeconds, GameContext ctx);
}
