package com.nangorblast.engine.loop;

import com.nangorblast.common.Tickable;
import com.nangorblast.common.Position;
import com.nangorblast.enemy.Boss;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.enemy.NormalEnemy;
import com.nangorblast.engine.GameContext;
import com.nangorblast.player.Player;

import java.util.ArrayList;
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
        Player player = ctx.getPlayer();
        List<Position> playerPositions = player == null ? List.of() : List.of(player.getPosition());
        List<Tickable> targets = new ArrayList<>();
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy instanceof NormalEnemy normal) {
                normal.setPlayerPositions(playerPositions);
            } else if (enemy instanceof Boss boss) {
                boss.setPlayerPositions(playerPositions);
            }
            targets.add(enemy);
        }
        // abis semua enemy gerak, cek ada yang nabrak player atau ngga
        targets.add(EnemyTask::hitPlayerOnContact);
        return targets;
    }

    private static void hitPlayerOnContact(double dtSeconds, GameContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null || !player.isAlive()) {
            return;
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy.isAlive() && enemy.getPosition().equals(player.getPosition())) {
                player.takeDamage(1);
                return;
            }
        }
    }
}
