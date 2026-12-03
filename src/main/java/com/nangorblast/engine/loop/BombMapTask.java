package com.nangorblast.engine.loop;

import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.rules.GameTimer;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.LavaTile;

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
        // TODO(integrasi): tambahkan ctx.getBombs() dan ctx.getExplosions().
        targets.add(timer);
        return targets;
    }
}
