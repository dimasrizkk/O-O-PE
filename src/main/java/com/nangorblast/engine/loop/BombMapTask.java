package com.nangorblast.engine.loop;

import com.nangorblast.bomb.BombManager;
import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.rules.GameTimer;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.LavaTile;
import com.nangorblast.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Cabang Bomb &amp; Map pada flowchart F09.3: siklus Lava, timer permainan,
 * dan (setelah integrasi) fuse Bomb serta durasi Explosion.
 */
public class BombMapTask extends TickTask<Tickable> {

    public static final String THREAD_NAME = "bomb-map-loop";

    private final GameTimer timer = new GameTimer();

    @Override
    public String threadName() {
        return THREAD_NAME;
    }

    @Override
    protected List<Tickable> targets(GameContext ctx) {
        List<Tickable> targets = new ArrayList<>();
        GameMap map = ctx.getCurrentMap();
        if (map != null) {
            targets.addAll(map.getTilesOfType(LavaTile.class));
        }
        if (ctx.getPlayer() != null) {
            targets.add(ctx.getPlayer());
        }
        // BombManager yang ngurus fuse bomb, ledakan berantai, sama damage ledakan
        targets.add(BombManager::update);
        targets.add(BombMapTask::hitPlayerOnLava);
        targets.add(timer);
        return targets;
    }

    // nyawa cuma berkurang sekali per erupsi, sisanya ketahan invulnerable abis respawn
    private static void hitPlayerOnLava(double dtSeconds, GameContext ctx) {
        Player player = ctx.getPlayer();
        GameMap map = ctx.getCurrentMap();
        if (player != null && map != null && player.isAlive()
                && map.isLavaDangerous(player.getPosition())) {
            player.takeDamage(1);
        }
    }
}
