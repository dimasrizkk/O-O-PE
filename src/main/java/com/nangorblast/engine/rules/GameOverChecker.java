package com.nangorblast.engine.rules;

import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameState;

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
        // TODO(integrasi): LOSE jika nyawa Player habis.
        // TODO(integrasi): WIN jika semua Normal Enemy + Hades kalah dan Player berdiri di exit.
        return Optional.empty();
    }
}
