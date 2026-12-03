package com.nangorblast.engine.input;

import com.nangorblast.engine.GameContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Meledakkan semua Remote Bomb milik Player (F02). */
public record DetonateCommand() implements Command {

    private static final Logger log = LoggerFactory.getLogger(DetonateCommand.class);

    @Override
    public void execute(GameContext ctx) {
        // TODO(integrasi): ledakkan setiap RemoteBomb di ctx.getBombs().
        log.debug("Detonate (Bomb belum terhubung)");
    }
}
