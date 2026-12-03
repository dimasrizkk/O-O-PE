package com.nangorblast.engine.input;

import com.nangorblast.common.Direction;
import com.nangorblast.engine.GameContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Gerak Player satu tile (F01). */
public record MoveCommand(Direction direction) implements Command {

    private static final Logger log = LoggerFactory.getLogger(MoveCommand.class);

    @Override
    public void execute(GameContext ctx) {
        // TODO(integrasi): ctx.getPlayer().move(direction, ctx.getCurrentMap());
        log.debug("Move {} (Player belum terhubung)", direction);
    }
}
