package com.nangorblast.engine.input;

import com.nangorblast.engine.GameContext;
import com.nangorblast.exception.BombPlacementException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Memasang bomb jenis terpilih di posisi Player (F02). */
public record PlaceBombCommand() implements Command {

    private static final Logger log = LoggerFactory.getLogger(PlaceBombCommand.class);

    @Override
    public void execute(GameContext ctx) {
        if (ctx.getPlayer() == null) {
            return;
        }
        // placeBomb udah sekalian masukin bomb ke ctx.getBombs()
        try {
            ctx.getPlayer().placeBomb(ctx);
        } catch (BombPlacementException e) {
            log.debug("Bomb ga bisa ditaruh: {}", e.getMessage());
        }
    }
}
