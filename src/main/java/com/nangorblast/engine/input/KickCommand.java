package com.nangorblast.engine.input;

import com.nangorblast.engine.GameContext;

/**
 * B02 Bomb Kick: menyiapkan tendangan. Arah dari {@link MoveCommand} berikutnya
 * dipakai untuk menendang bomb di sebelah Player ke arah itu.
 */
public record KickCommand() implements Command {

    @Override
    public void execute(GameContext ctx) {
        ctx.setKickArmed(true);
    }
}
