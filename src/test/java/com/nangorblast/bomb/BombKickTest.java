package com.nangorblast.bomb;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.input.Command;
import com.nangorblast.engine.input.KickCommand;
import com.nangorblast.engine.input.MoveCommand;
import com.nangorblast.engine.input.PlaceBombCommand;
import com.nangorblast.engine.loop.BombMapTask;
import com.nangorblast.engine.loop.PlayerActionTask;
import com.nangorblast.engine.loop.SnapshotBuilder;
import com.nangorblast.engine.rules.GameInitializer;
import com.nangorblast.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * B02 Bomb Kick di map Red Mountain.
 * Baris 1: {@code #P..D...H...X#}, baris 3: {@code #...H...H....#}.
 */
class BombKickTest {

    private final GameContext ctx = new GameContext();
    private Player player;

    @BeforeEach
    void setUp() {
        new GameInitializer(Path.of("config/maps/red_mountain.txt"), 300).initialize(ctx);
        ctx.getEnemies().clear(); // supaya jalur luncuran hanya ditentukan map
        player = ctx.getPlayer();
    }

    private Bomb placeBomb(int x, int y) {
        Bomb bomb = BombFactory.createBomb(BombType.NORMAL, new Position(x, y), player, 1);
        ctx.getBombs().add(bomb);
        return bomb;
    }

    @Test
    void kickedBombSlidesUntilBlock() {
        Bomb bomb = placeBomb(2, 1);

        assertTrue(bomb.kick(Direction.RIGHT, ctx));
        bomb.update(1.0, ctx);

        assertEquals(new Position(3, 1), bomb.getPosition()); // berhenti sebelum block D di (4,1)
        assertFalse(bomb.isSliding());
    }

    @Test
    void cannotKickIntoBlock() {
        Bomb bomb = placeBomb(3, 1);

        assertFalse(bomb.kick(Direction.RIGHT, ctx));
        assertEquals(new Position(3, 1), bomb.getPosition());
    }

    @Test
    void slidesOverLavaAndStopsBeforePlayer() {
        ctx.setPlayer(new Player(new Position(5, 3)));
        Bomb bomb = placeBomb(2, 3);

        assertTrue(bomb.kick(Direction.RIGHT, ctx));
        bomb.update(1.0, ctx);

        assertEquals(new Position(4, 3), bomb.getPosition()); // berhenti di lava (4,3), sebelum Player (5,3)
    }

    @Test
    void slidesAtMostMaxKickTiles() {
        Bomb bomb = placeBomb(1, 3); // baris 3 masih kosong sampai x=12

        assertTrue(bomb.kick(Direction.RIGHT, ctx));
        bomb.update(1.0, ctx);

        assertEquals(new Position(1 + Bomb.MAX_KICK_TILES, 3), bomb.getPosition());
        assertFalse(bomb.isSliding());
    }

    @Test
    void slidesOneTilePerStep() {
        Bomb bomb = placeBomb(1, 3);
        bomb.kick(Direction.RIGHT, ctx);

        bomb.update(1.0 / Bomb.SLIDE_SPEED, ctx);

        assertEquals(new Position(2, 3), bomb.getPosition());
        assertTrue(bomb.isSliding());
    }

    private void runCommands(Command... commands) {
        BlockingQueue<Command> queue = new LinkedBlockingQueue<>(List.of(commands));
        new PlayerActionTask(queue).runFrame(0.016, ctx);
    }

    @Test
    void walkingIntoBombDoesNotKick() {
        Bomb bomb = placeBomb(2, 1); // tepat di kanan spawn Player (1,1)

        runCommands(new MoveCommand(Direction.RIGHT));

        assertFalse(bomb.isSliding());
        assertEquals(new Position(1, 1), player.getPosition()); // bomb tetap menghalangi
    }

    @Test
    void kickKeyThenDirectionKicksThroughGameLoopTasks() {
        Bomb bomb = placeBomb(2, 1);

        runCommands(new KickCommand(), new MoveCommand(Direction.RIGHT));
        assertTrue(bomb.isSliding());
        assertEquals(new Position(1, 1), player.getPosition()); // Player tidak ikut pindah
        assertFalse(ctx.isKickArmed());

        new BombMapTask().runFrame(1.0, ctx);
        assertEquals(new Position(3, 1), bomb.getPosition());
    }

    @Test
    void kickBombOnOwnTileRightAfterPlacing() {
        // Player di spawn (1,1), pasang bomb di tempat, lalu langsung K + kanan
        runCommands(new PlaceBombCommand(), new KickCommand(), new MoveCommand(Direction.RIGHT));

        Bomb bomb = ctx.getBombs().get(0);
        assertTrue(bomb.isSliding());
        assertEquals(new Position(1, 1), player.getPosition()); // Player tetap di tempat

        new BombMapTask().runFrame(1.0, ctx);
        assertEquals(new Position(3, 1), bomb.getPosition()); // (2,1), (3,1), berhenti sebelum block D
    }

    @Test
    void kickWithoutBombInThatDirectionDoesNothing() {
        runCommands(new KickCommand(), new MoveCommand(Direction.DOWN));

        assertEquals(new Position(1, 1), player.getPosition()); // arah dipakai untuk kick, bukan jalan
        assertFalse(ctx.isKickArmed());

        runCommands(new MoveCommand(Direction.DOWN));
        assertEquals(new Position(1, 2), player.getPosition()); // setelah itu jalan normal lagi
    }

    @Test
    void blockedKickLeavesBombAndPlayerInPlace() {
        player = new Player(new Position(2, 1));
        ctx.setPlayer(player);
        Bomb bomb = placeBomb(3, 1); // di belakangnya block D (4,1)

        runCommands(new KickCommand(), new MoveCommand(Direction.RIGHT));

        assertFalse(bomb.isSliding());
        assertEquals(new Position(3, 1), bomb.getPosition());
        assertEquals(new Position(2, 1), player.getPosition());
    }

    @Test
    void fuseKeepsRunningAndExplodesAtNewPosition() {
        Bomb bomb = placeBomb(2, 1);
        bomb.kick(Direction.RIGHT, ctx);

        BombManager.update(3.0, ctx); // fuse Normal Bomb 3 detik

        assertTrue(ctx.getBombs().isEmpty());
        assertEquals(1, ctx.getExplosions().size());
        assertTrue(ctx.getExplosions().get(0).getArea().contains(new Position(3, 1)));
    }

    private char playerSymbol() {
        GameSnapshot snap = SnapshotBuilder.build(ctx, null);
        return snap.items().stream()
                .filter(i -> i.position().equals(player.getPosition()) && i.layer() == player.getLayer())
                .findFirst().orElseThrow().symbol();
    }

    @Test
    void kickShowsRaisedLegPoseThenBackToNormal() {
        placeBomb(2, 1);
        assertEquals('P', playerSymbol());

        runCommands(new KickCommand(), new MoveCommand(Direction.RIGHT));
        assertEquals('>', playerSymbol()); // kaki terangkat ke kanan

        PlayerActionTask task = new PlayerActionTask(new LinkedBlockingQueue<>());
        task.runFrame(GameContext.KICK_POSE_SECONDS, ctx); // frame tanpa tombol tetap menghitung pose
        assertEquals('P', playerSymbol());
    }

    @Test
    void kickLeftShowsLeftPose() {
        player = new Player(new Position(3, 3));
        ctx.setPlayer(player);
        placeBomb(2, 3);

        runCommands(new KickCommand(), new MoveCommand(Direction.LEFT));

        assertEquals('<', playerSymbol());
    }

    @Test
    void failedKickHasNoPose() {
        runCommands(new KickCommand(), new MoveCommand(Direction.DOWN));

        assertEquals('P', playerSymbol());
    }
}
