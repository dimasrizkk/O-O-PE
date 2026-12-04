package com.nangorblast.engine.rules;

import com.nangorblast.enemy.BossPhaseManager;
import com.nangorblast.enemy.DifficultyStrategy;
import com.nangorblast.enemy.EnemyFactory;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameState;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.MapLoader;
import com.nangorblast.map.MapValidator;
import com.nangorblast.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/**
 * Menyiapkan satu sesi permainan (F00.1, F00.2, F00.3): memuat dan memvalidasi
 * map, mengisi {@link GameContext}, lalu mengubah state menjadi PLAYING.
 */
public class GameInitializer {

    private static final Logger log = LoggerFactory.getLogger(GameInitializer.class);

    private final Path mapFile;
    private final int timerSeconds;
    private final MapLoader loader;
    private final MapValidator validator;

    public GameInitializer(Path mapFile, int timerSeconds) {
        this(mapFile, timerSeconds, new MapLoader(), new MapValidator());
    }

    GameInitializer(Path mapFile, int timerSeconds, MapLoader loader, MapValidator validator) {
        this.mapFile = mapFile;
        this.timerSeconds = timerSeconds;
        this.loader = loader;
        this.validator = validator;
    }

    /**
     * Game baru dari menu (MENU -> PLAYING).
     *
     * @throws com.nangorblast.exception.GameInitException jika map tidak terbaca atau
     *         tidak valid (F00.3 no. 7); state tetap MENU sehingga permainan tidak dimulai
     */
    public void initialize(GameContext ctx) {
        GameMap map = loader.load(mapFile);
        validator.validate(map);

        ctx.withLock(() -> {
            ctx.reset(timerSeconds);
            ctx.setCurrentMap(map);
            spawnEntities(ctx, map);
        });
        log.info("Map {} dimuat, timer {} detik, difficulty {}", mapFile, timerSeconds, ctx.getDifficulty().name());
        ctx.getStateManager().transitionTo(GameState.PLAYING);
    }

    /**
     * Restart dari menu pause (F00.4, PAUSED -> PLAYING): map yang sama dipakai
     * lagi, semua block berdiri lagi, Lava kembali DORMANT, score dan timer ke
     * nilai awal.
     */
    public void restart(GameContext ctx) {
        ctx.withLock(() -> {
            GameMap map = ctx.getCurrentMap();
            if (map == null) {
                throw new IllegalStateException("Restart sebelum initialize()");
            }
            map.reset();
            ctx.reset(timerSeconds);
            spawnEntities(ctx, map);
        });
        log.info("Permainan di-restart");
        ctx.getStateManager().transitionTo(GameState.PLAYING);
    }

    // player baru di spawn, enemy dan sequential boss dibuat ulang sesuai difficulty
    private static void spawnEntities(GameContext ctx, GameMap map) {
        DifficultyStrategy difficulty = ctx.getDifficulty();
        ctx.setPlayer(new Player(map.getPlayerSpawn()));
        ctx.getEnemies().clear();
        ctx.getEnemies().addAll(EnemyFactory.createNormalEnemies(map, difficulty));

        BossPhaseManager bossManager = EnemyFactory.createSequentialBossManager(map, difficulty);
        ctx.setBossPhaseManager(bossManager);
        ctx.getEnemies().add(bossManager.getActiveBoss());

        ctx.getBombs().clear();
        ctx.getExplosions().clear();
        ctx.getPowerUps().clear();
    }
}