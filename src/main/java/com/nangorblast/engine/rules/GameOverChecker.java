package com.nangorblast.engine.rules;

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
        boolean semuaKalah = ctx.getEnemies().stream().noneMatch(Enemy::isAlive);
        if (semuaKalah && player.getPosition().equals(ctx.getCurrentMap().getExit())) {
            // bonus akhir: 100 per sisa nyawa, 10 per sisa detik
            int sisaDetik = (int) Math.ceil(ctx.getRemainingTime());
            ctx.addScore(player.getLives() * 100 + sisaDetik * 10);
            return Optional.of(GameState.WIN);
        }
        return Optional.empty();
    }
}
