package com.nangorblast.engine.input;

import com.nangorblast.engine.GameContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Memasang bomb jenis terpilih di posisi Player (F02). */
public record PlaceBombCommand() implements Command {

    private static final Logger log = LoggerFactory.getLogger(PlaceBombCommand.class);

    @Override
    public void execute(GameContext ctx) {
        // TODO(integrasi): ctx.getPlayer().placeBomb(ctx) lalu tambahkan bomb ke ctx.getBombs().
        log.debug("Place bomb (Player belum terhubung)");
    }
}
