package com.nangorblast.ui.screen;

import com.nangorblast.engine.GameState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameOverScreenTest {

    @Test
    void loseByTimerShowsReasonAndScore() {
        var lines = new GameOverScreen(GameState.LOSE, 300, 0).buildLines();

        assertEquals("# GAME OVER", lines.get(0));
        assertTrue(lines.contains("Waktu habis."));
        assertTrue(lines.contains("Skor akhir : 300"));
    }

    @Test
    void winShowsWinTitle() {
        assertEquals("# KAMU MENANG!", new GameOverScreen(GameState.WIN, 1500, 120).buildLines().get(0));
    }

    @Test
    void rejectsNonFinalState() {
        assertThrows(IllegalArgumentException.class, () -> new GameOverScreen(GameState.PAUSED, 0, 10));
    }
}
