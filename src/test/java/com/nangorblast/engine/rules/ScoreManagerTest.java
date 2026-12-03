package com.nangorblast.engine.rules;

import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScoreManagerTest {

    private final GameContext ctx = new GameContext();
    private final ScoreManager scoreManager = new ScoreManager();

    @BeforeEach
    void setUp() {
        ctx.reset(300);
        ctx.setPlayer(new Player(new Position(1, 1)));
    }

    @Test
    void bonusIsHundredPerLifeAndTenPerSecond() {
        ctx.setRemainingTime(42);
        // 3 nyawa awal x 100 + 42 detik x 10
        assertEquals(300 + 420, scoreManager.winBonus(ctx));
    }

    @Test
    void lostLivesReduceBonus() {
        ctx.setRemainingTime(0);
        ctx.getPlayer().takeDamage(1);
        assertEquals(200, scoreManager.winBonus(ctx));
    }

    @Test
    void remainingTimeIsRoundedUpLikeHud() {
        ctx.setRemainingTime(12.3);
        assertEquals(300 + 130, scoreManager.winBonus(ctx));
    }

    @Test
    void applyAddsBonusOnTopOfEnemyPoints() {
        ctx.addScore(100 + 500); // satu Normal Enemy + Hades
        ctx.setRemainingTime(10);

        int bonus = scoreManager.applyWinBonus(ctx);

        assertEquals(300 + 100, bonus);
        assertEquals(600 + 400, ctx.getScore());
    }

    @Test
    void restartResetsScoreToZero() {
        ctx.addScore(1234);
        ctx.reset(300);
        assertEquals(0, ctx.getScore());
    }
}
