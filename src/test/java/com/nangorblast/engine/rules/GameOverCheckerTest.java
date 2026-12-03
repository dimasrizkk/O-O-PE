package com.nangorblast.engine.rules;

import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameState;
import com.nangorblast.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Kondisi akhir F09.4 pada map Red Mountain. */
class GameOverCheckerTest {

    private final GameContext ctx = new GameContext();
    private final GameOverChecker checker = new GameOverChecker();
    private Position exit;

    @BeforeEach
    void setUp() {
        new GameInitializer(Path.of("config/maps/red_mountain.txt"), 300).initialize(ctx);
        exit = ctx.getMap().getExit();
    }

    @Test
    void freshGameKeepsRunning() {
        assertFalse(ctx.getEnemies().isEmpty());
        assertEquals(Optional.empty(), checker.check(ctx));
    }

    @Test
    void allEnemiesDefeatedAndPlayerOnExitIsWin() {
        ctx.getEnemies().clear();
        ctx.setPlayer(new Player(exit));
        assertEquals(Optional.of(GameState.WIN), checker.check(ctx));
    }

    @Test
    void checkDoesNotChangeScore() {
        // Bonus WIN diberikan ScoreManager lewat GameLoop, bukan oleh check().
        ctx.getEnemies().clear();
        ctx.setPlayer(new Player(exit));
        ctx.addScore(500);

        checker.check(ctx);
        checker.check(ctx);

        assertEquals(500, ctx.getScore());
    }

    @Test
    void standingOnExitWithEnemiesLeftIsNotWin() {
        ctx.setPlayer(new Player(exit));
        assertEquals(Optional.empty(), checker.check(ctx));
    }

    @Test
    void allEnemiesDefeatedButNotOnExitIsNotWin() {
        ctx.getEnemies().clear();
        assertEquals(Optional.empty(), checker.check(ctx));
    }

    @Test
    void noLivesLeftIsLose() {
        Player player = ctx.getPlayer();
        for (int i = 0; i < 3; i++) {
            player.takeDamage(1);
            player.update(0.0, ctx); // respawn (kebal 1,5 detik dimulai)
            player.update(2.0, ctx); // waktu kebal habis
        }
        assertFalse(player.isAlive());
        assertEquals(Optional.of(GameState.LOSE), checker.check(ctx));
    }

    @Test
    void timeUpIsLoseEvenOnExit() {
        ctx.getEnemies().clear();
        ctx.setPlayer(new Player(exit));
        ctx.setRemainingTime(0);
        assertEquals(Optional.of(GameState.LOSE), checker.check(ctx));
    }
}
