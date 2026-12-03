package com.nangorblast.ui.screen;

import com.nangorblast.engine.GameState;
import com.nangorblast.ui.ScreenManager;

import java.io.IOException;
import java.util.List;

/** Layar akhir permainan (F09.4): menang/kalah dan skor akhir, lalu kembali ke menu. */
public class GameOverScreen implements UiScreen<Void> {

    private final GameState result;
    private final int finalScore;
    private final int remainingSeconds;

    public GameOverScreen(GameState result, int finalScore, int remainingSeconds) {
        if (!result.isGameOver()) {
            throw new IllegalArgumentException("Bukan state akhir: " + result);
        }
        this.result = result;
        this.finalScore = finalScore;
        this.remainingSeconds = remainingSeconds;
    }

    @Override
    public Void show(ScreenManager screen) throws IOException {
        // Buang tombol yang masih tertekan dari gameplay supaya layar ini tidak langsung tertutup.
        while (screen.pollKey() != null) {
            // kosongkan
        }
        screen.showAndWait(buildLines(), "Tekan tombol apa saja untuk kembali ke menu.");
        return null;
    }

    List<String> buildLines() {
        boolean win = result == GameState.WIN;
        return List.of(
                win ? "# KAMU MENANG!" : "# GAME OVER",
                "",
                win ? "Hades kalah dan kamu berhasil keluar dari Red Mountain."
                        : (remainingSeconds <= 0 ? "Waktu habis." : "Nyawa habis."),
                "",
                "Skor akhir : " + finalScore,
                "Sisa waktu : " + remainingSeconds + " detik");
    }
}
