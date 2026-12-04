package com.nangorblast.engine.rules;

import com.nangorblast.enemy.Boss;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameState;
import com.nangorblast.player.Player;

import java.util.Optional;

/** Pengecekan akhir permainan setiap frame (kotak GAME OVER? pada flowchart F09.3, F09.4). */
public class GameOverChecker {

    /**
     * @return WIN atau LOSE jika permainan berakhir, kosong jika masih berjalan.
     *         Dipanggil saat world lock sudah dipegang.
     */
    public Optional<GameState> check(GameContext ctx) {
        if (ctx.getRemainingTime() <= 0) {
            return Optional.of(GameState.LOSE);
        }
        Player player = ctx.getPlayer();
        if (player == null) {
            return Optional.empty();
        }
        if (!player.isAlive()) {
            return Optional.of(GameState.LOSE);
        }
        boolean noAliveEnemies = ctx.getEnemies().stream().noneMatch(Enemy::isAlive);
        boolean hasBossInWorld = ctx.getEnemies().stream().anyMatch(enemy -> enemy instanceof Boss);
        boolean bossPhaseDone = !hasBossInWorld
                || ctx.getBossPhaseManager() == null
                || ctx.getBossPhaseManager().isAllBossesDefeated();
        boolean semuaKalah = noAliveEnemies && bossPhaseDone;
        // bonus akhir pas menang diurus ScoreManager, di sini cuma nentuin menang atau ngga
        if (semuaKalah && player.getPosition().equals(ctx.getCurrentMap().getExit())) {
            return Optional.of(GameState.WIN);
        }
        return Optional.empty();
    }
}