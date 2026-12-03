package com.nangorblast.engine.input;

import com.nangorblast.engine.GameContext;

/**
 * Satu aksi pemain (pola Command). Dibuat oleh {@link InputThread} dari tombol
 * yang ditekan, diantrekan, lalu dijalankan oleh {@code PlayerActionTask} pada
 * frame berikutnya. Dengan begitu thread input tidak pernah menyentuh state dunia.
 */
@FunctionalInterface
public interface Command {

    /** Dipanggil oleh thread player-action saat world lock sudah dipegang. */
    void execute(GameContext ctx);
}
