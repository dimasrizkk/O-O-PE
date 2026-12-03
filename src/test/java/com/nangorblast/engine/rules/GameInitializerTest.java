package com.nangorblast.engine.rules;

import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.GameState;
import com.nangorblast.engine.loop.SnapshotBuilder;
import com.nangorblast.exception.GameInitException;
import com.nangorblast.map.Block;
import com.nangorblast.map.LavaState;
import com.nangorblast.map.LavaTile;
import com.nangorblast.player.Player;
import com.nangorblast.powerup.PowerUp;
import com.nangorblast.powerup.PowerUpType;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameInitializerTest {

    private static final Path RED_MOUNTAIN = Path.of("config/maps/red_mountain.txt");
    private static final GameSnapshot.Hud HUD = new GameSnapshot.Hud(3, 0, 300, "Normal", 0, 1, 1, null);

    private final GameContext ctx = new GameContext();

    @Test
    void validMapStartsGame() {
        ctx.addScore(50);
        new GameInitializer(RED_MOUNTAIN, 300).initialize(ctx);

        assertNotNull(ctx.getCurrentMap());
        assertEquals(0, ctx.getScore());
        assertEquals(300, ctx.getRemainingTime());
        assertEquals(GameState.PLAYING, ctx.getGameState());
    }

    @Test
    void invalidMapDoesNotStartGame() {
        GameInitializer init = new GameInitializer(Path.of("src/test/resources/maps/tanpa_exit.txt"), 300);

        assertThrows(GameInitException.class, () -> init.initialize(ctx));
        assertNull(ctx.getCurrentMap());
        assertEquals(GameState.MENU, ctx.getGameState());
    }

    @Test
    void missingFileDoesNotStartGame() {
        GameInitializer init = new GameInitializer(Path.of("tidak-ada.txt"), 300);

        assertThrows(GameInitException.class, () -> init.initialize(ctx));
        assertEquals(GameState.MENU, ctx.getGameState());
    }

    @Test
    void restartFromPauseResetsTimerScoreAndLava() {
        GameInitializer init = new GameInitializer(RED_MOUNTAIN, 300);
        init.initialize(ctx);
        ctx.addScore(100);
        ctx.setRemainingTime(42);
        LavaTile lava = ctx.getCurrentMap().getTilesOfType(LavaTile.class).get(0);
        lava.advance(3.5);
        ctx.getStateManager().transitionTo(GameState.PAUSED);

        init.restart(ctx);

        assertEquals(0, ctx.getScore());
        assertEquals(300, ctx.getRemainingTime());
        assertEquals(LavaState.DORMANT, lava.getState());
        assertEquals(GameState.PLAYING, ctx.getGameState());
    }

    @Test
    void restartGivesFreshPlayerEnemiesAndMap() throws Exception {
        GameInitializer init = new GameInitializer(RED_MOUNTAIN, 300);
        init.initialize(ctx);
        int enemyCount = ctx.getEnemies().size();
        Player oldPlayer = ctx.getPlayer();
        oldPlayer.takeDamage(1);
        oldPlayer.addBombCapacity();
        oldPlayer.placeBomb(ctx);
        ctx.getEnemies().clear(); // anggap semua enemy sudah kalah
        ctx.getPowerUps().add(new PowerUp(new Position(2, 1), PowerUpType.HEART));
        Position block = new Position(4, 1); // 'D' di Red Mountain
        ((Block) ctx.getMap().getTile(block)).destroy();
        ctx.getStateManager().transitionTo(GameState.PAUSED);

        init.restart(ctx);

        Player player = ctx.getPlayer();
        assertNotSame(oldPlayer, player);
        assertEquals(ctx.getMap().getPlayerSpawn(), player.getPosition());
        assertEquals(3, player.getLives());
        assertEquals(1, player.getBombCapacity());
        assertEquals(0, player.getActiveBombs());
        assertEquals(enemyCount, ctx.getEnemies().size());
        assertTrue(ctx.getBombs().isEmpty());
        assertTrue(ctx.getExplosions().isEmpty());
        assertTrue(ctx.getPowerUps().isEmpty());
        assertFalse(ctx.getMap().isWalkable(block)); // block berdiri lagi
    }

    @Test
    void snapshotShowsMapAndSpawnMarkers() {
        new GameInitializer(RED_MOUNTAIN, 300).initialize(ctx);
        GameSnapshot snapshot = SnapshotBuilder.build(ctx, HUD);

        assertEquals('#', snapshot.tileAt(0, 0));
        assertEquals('X', snapshot.tileAt(12, 1));
        assertEquals('.', snapshot.tileAt(1, 1)); // spawn Player berupa lantai
        assertTrue(snapshot.items().stream()
                .anyMatch(i -> i.symbol() == 'P' && i.position().x() == 1 && i.position().y() == 1));
        assertEquals(7, snapshot.items().size()); // 1 P + 5 E + 1 B
    }
}
