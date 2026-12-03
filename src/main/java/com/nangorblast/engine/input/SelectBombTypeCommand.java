package com.nangorblast.engine.input;

import com.nangorblast.engine.GameContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Memilih jenis bomb yang akan dipasang berikutnya (F02). */
public record SelectBombTypeCommand(Type type) implements Command {

    private static final Logger log = LoggerFactory.getLogger(SelectBombTypeCommand.class);

    /** Jenis yang bisa dipilih lewat tombol. Remote Bomb didapat dari Power-Up. */
    public enum Type {
        NORMAL,
        PUMPED
    }

    @Override
    public void execute(GameContext ctx) {
        // TODO(integrasi): ctx.getPlayer().selectBomb(...) memakai BombType milik tim.
        log.debug("Pilih bomb {} (Player belum terhubung)", type);
    }
}
