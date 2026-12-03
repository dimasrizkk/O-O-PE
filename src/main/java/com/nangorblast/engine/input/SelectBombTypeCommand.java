package com.nangorblast.engine.input;

import com.nangorblast.bomb.BombType;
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
        if (ctx.getPlayer() != null) {
            ctx.getPlayer().selectBomb(BombType.valueOf(type.name()));
        }
        log.debug("Pilih bomb {}", type);
    }
}
