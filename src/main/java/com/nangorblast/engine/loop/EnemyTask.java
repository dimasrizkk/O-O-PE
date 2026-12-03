package com.nangorblast.engine.loop;

import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;

import java.util.List;

/** Cabang Enemy pada flowchart F09.3: menggerakkan Normal Enemy dan Hades. */
public class EnemyTask extends TickTask<Tickable> {

    public static final String THREAD_NAME = "enemy-loop";

    @Override
    public String threadName() {
        return THREAD_NAME;
    }

    @Override
    protected List<Tickable> targets(GameContext ctx) {
        // TODO(integrasi): kembalikan salinan ctx.getEnemies() (Normal Enemy + Hades)
        //   setelah kelas Enemy dari tim masuk ke GameContext.
        return List.of();
    }
}
