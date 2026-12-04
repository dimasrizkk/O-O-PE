package com.nangorblast.engine.loop;

import com.nangorblast.common.Position;
import com.nangorblast.common.Tickable;
import com.nangorblast.enemy.Boss;
import com.nangorblast.enemy.BossPhaseManager;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.enemy.Hades;
import com.nangorblast.enemy.NormalEnemy;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;
import com.nangorblast.player.Player;

import java.util.ArrayList;
import java.util.List;

/** Cabang Enemy pada flowchart F09.3: menggerakkan Normal Enemy dan Boss. */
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
        // sinkronkan boss aktif jika BossPhaseManager baru memunculkan DimasGanteng
        targets.add(EnemyTask::syncBossPhase);
        // abis semua enemy gerak, cek player ketabrak atau kena jurus Boss
        targets.add(EnemyTask::hitPlayer);
        return targets;
    }

    private static void syncBossPhase(double dtSeconds, GameContext ctx) {
        BossPhaseManager mgr = ctx.getBossPhaseManager();
        if (mgr == null || mgr.getActiveBoss() == null) {
            return;
        }
        Boss nextBoss = mgr.getActiveBoss();
        if (!ctx.getEnemies().contains(nextBoss)) {
            // Hapus Hades yang sudah mati agar tidak bertumpuk dengan DimasGanteng
            ctx.getEnemies().removeIf(enemy -> enemy instanceof Hades && !enemy.isAlive());

            // Jika player kebetulan berdiri tepat di tile spawn DimasGanteng, geser ke tile walkable terdekat
            Player player = ctx.getPlayer();
            GameMap map = ctx.getCurrentMap();
            if (player != null && map != null && nextBoss.getPosition().equals(player.getPosition())) {
                int bx = nextBoss.getPosition().x();
                int by = nextBoss.getPosition().y();
                List<Position> candidates = List.of(
                        new Position(bx, by - 1),
                        new Position(bx, by + 1),
                        new Position(bx - 1, by),
                        new Position(bx + 1, by)
                );
                for (Position candidate : candidates) {
                    if (map.isWalkable(candidate) && !candidate.equals(player.getPosition())) {
                        nextBoss.teleportTo(candidate);
                        break;
                    }
                }
            }
            ctx.getEnemies().add(nextBoss);
        }
    }

    private static void hitPlayer(double dtSeconds, GameContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null || !player.isAlive()) {
            return;
        }
        for (Enemy enemy : ctx.getEnemies()) {
            boolean nabrak = enemy.isAlive() && enemy.getPosition().equals(player.getPosition());
            boolean kenaJurus = enemy instanceof Boss boss && boss.isTileInActiveAttack(player.getPosition());
            if (nabrak || kenaJurus) {
                // abis kena, player kebal sebentar jadi ga langsung habis nyawanya
                player.takeDamage(1);
                return;
            }
        }
    }
}