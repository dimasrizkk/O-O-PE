package com.nangorblast.engine.input;

import com.nangorblast.bomb.BombManager;
import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gerak Player satu tile (F01). Kalau tombol kick baru ditekan ({@link KickCommand}),
 * arah ini dipakai untuk menendang bomb (B02), bukan untuk bergerak: bomb di tile Player
 * sendiri kalau ada, kalau tidak bomb di tile sebelahnya.
 */
public record MoveCommand(Direction direction) implements Command {

    private static final Logger log = LoggerFactory.getLogger(MoveCommand.class);

    @Override
    public void execute(GameContext ctx) {
        if (ctx.getPlayer() == null) {
            return;
        }
        if (ctx.isKickArmed()) {
            ctx.setKickArmed(false);
            // Bomb yang sedang diinjak Player (baru dipasang) didahulukan, kalau tidak ada
            // baru bomb di tile sebelah ke arah tendangan.
            Position here = ctx.getPlayer().getPosition();
            Position target = BombManager.hasBombAt(ctx, here) ? here : here.translate(direction);
            boolean kicked = BombManager.kickBombAt(ctx, target, direction);
            if (kicked) {
                ctx.startKickPose(direction);
            }
            log.debug("Kick {}: {}", direction, kicked ? "bomb meluncur" : "tidak ada bomb / terhalang");
            return;
        }
        ctx.getPlayer().move(direction, ctx);
        log.debug("Move {}", direction);
    }
}
