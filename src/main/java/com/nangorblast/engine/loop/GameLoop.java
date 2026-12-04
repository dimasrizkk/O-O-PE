package com.nangorblast.engine.loop;

import com.nangorblast.enemy.Boss;
import com.nangorblast.enemy.BossPhaseManager;
import com.nangorblast.enemy.DimasGanteng;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.GameState;
import com.nangorblast.engine.rules.GameOverChecker;
import com.nangorblast.engine.rules.ScoreManager;
import com.nangorblast.exception.GameLoopException;
import com.nangorblast.player.Player;
import com.nangorblast.ui.Renderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/**
 * Game loop per-frame sesuai flowchart F09.3 (hlm. 49). Setiap frame:
 *
 * <ol>
 *   <li>fork: semua {@link FrameTask} (Enemy, Player Action, Bomb &amp; Map)
 *       dijalankan bersamaan, masing-masing di thread bernamanya sendiri;</li>
 *   <li>join: tunggu sampai semuanya selesai;</li>
 *   <li>PRINT MAP: snapshot diambil di bawah world lock lalu digambar tanpa lock;</li>
 *   <li>GAME OVER?: {@link GameOverChecker} menentukan WIN/LOSE;</li>
 *   <li>tidur sisa waktu frame, lalu ulang selama state masih PLAYING.</li>
 * </ol>
 *
 * <p>Pause (F09.5) tidak memakai lock tambahan: begitu state berubah menjadi
 * PAUSED, loop berhenti mengirim frame dan {@link GameClock} dibekukan.
 * {@link #run()} bisa dipanggil lagi untuk resume.
 */
public class GameLoop implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(GameLoop.class);

    private final GameContext ctx;
    private final Renderer renderer;
    private final GameOverChecker gameOverChecker;
    private final ScoreManager scoreManager = new ScoreManager();
    private final GameClock clock;
    private final long frameNanos;
    /** Tiap task punya executor 1-thread sendiri supaya nama thread-nya tetap (enemy-loop, dst.). */
    private final Map<FrameTask, ExecutorService> taskThreads = new LinkedHashMap<>();
    private long frameCount;

    public GameLoop(GameContext ctx, Renderer renderer, GameOverChecker gameOverChecker,
                    GameClock clock, int frameMillis, List<? extends FrameTask> tasks) {
        this.ctx = ctx;
        this.renderer = renderer;
        this.gameOverChecker = gameOverChecker;
        this.clock = clock;
        this.frameNanos = TimeUnit.MILLISECONDS.toNanos(frameMillis);
        for (FrameTask task : tasks) {
            taskThreads.put(task, Executors.newSingleThreadExecutor(named(task.threadName())));
        }
        clock.freeze(); // waktu baru berjalan saat run()
    }

    /**
     * Menjalankan frame terus-menerus selama state PLAYING.
     *
     * @return state saat loop berhenti: PAUSED, WIN, atau LOSE
     * @throws GameLoopException jika salah satu task gagal atau thread diinterupsi
     */
    public GameState run() {
        clock.unfreeze();
        log.info("Game loop berjalan ({} ms/frame, task: {})",
                TimeUnit.NANOSECONDS.toMillis(frameNanos), taskNames());
        try {
            while (ctx.getStateManager().is(GameState.PLAYING)) {
                long start = System.nanoTime();
                runFrame();
                sleepUntilNextFrame(start);
            }
        } finally {
            clock.freeze();
        }
        GameState state = ctx.getGameState();
        log.info("Game loop berhenti setelah frame ke-{}: {}", frameCount, state);
        return state;
    }

    /** Satu putaran flowchart F09.3 (tanpa tidur). */
    public void runFrame() {
        double dt = clock.delta();
        forkJoin(dt);

        GameSnapshot snapshot = ctx.withLockGet(() -> SnapshotBuilder.build(ctx, buildHud(ctx)));
        renderer.render(snapshot);

        checkGameOver();
        frameCount++;
    }

    public long getFrameCount() {
        return frameCount;
    }

    private void forkJoin(double dt) {
        List<Future<?>> running = new ArrayList<>(taskThreads.size());
        taskThreads.forEach((task, thread) -> running.add(thread.submit(() -> task.runFrame(dt, ctx))));
        for (Future<?> future : running) {
            try {
                future.get();
            } catch (ExecutionException e) {
                throw new GameLoopException("Task frame gagal", e.getCause());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new GameLoopException("Game loop diinterupsi", e);
            }
        }
    }

    private void checkGameOver() {
        // Kalau pemain baru saja pause di frame ini, cek ditunda sampai resume.
        if (!ctx.getStateManager().is(GameState.PLAYING)) {
            return;
        }
        // Cek dan bonus WIN dalam satu lock, supaya sisa timer yang dihitung sama
        // dengan saat kondisi WIN terpenuhi. LOSE tidak mendapat bonus (F08).
        ctx.withLockGet(() -> {
            Optional<GameState> end = gameOverChecker.check(ctx);
            if (end.isPresent() && end.get() == GameState.WIN) {
                scoreManager.applyWinBonus(ctx);
            }
            return end;
        }).ifPresent(end -> ctx.getStateManager().transitionTo(end));
    }

    private void sleepUntilNextFrame(long frameStart) {
        long rest = frameNanos - (System.nanoTime() - frameStart);
        if (rest <= 0) {
            return;
        }
        try {
            TimeUnit.NANOSECONDS.sleep(rest);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GameLoopException("Game loop diinterupsi", e);
        }
    }

    /** HUD diambil dari GameContext tiap frame. Dipanggil saat world lock dipegang. */
    static GameSnapshot.Hud buildHud(GameContext ctx) {
        int seconds = (int) Math.ceil(ctx.getRemainingTime());
        Player player = ctx.getPlayer();
        if (player == null) {
            return new GameSnapshot.Hud(3, ctx.getScore(), seconds, "Normal", 0, 1, 1, null, false);
        }
        String bomb = player.getSelectedBomb().name();
        bomb = bomb.charAt(0) + bomb.substring(1).toLowerCase();
        return new GameSnapshot.Hud(player.getLives(), ctx.getScore(), seconds, bomb,
                player.getActiveBombs(), player.getBombCapacity(), player.getBlastRange(),
                bossStatus(ctx), player.isRemoteUnlocked());
    }

    // contoh: "Hades 6/8", "Dimas 4/4", atau "Kalah" kalau semua boss udah mati
    private static String bossStatus(GameContext ctx) {
        BossPhaseManager mgr = ctx.getBossPhaseManager();
        if (mgr != null && mgr.getActiveBoss() != null) {
            Boss active = mgr.getActiveBoss();
            String name = (active instanceof DimasGanteng) ? "Dimas" : "Hades";
            return active.isAlive()
                    ? name + " " + active.getHealth() + "/" + active.getMaxHealth()
                    : "Kalah";
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy instanceof Boss boss) {
                return boss.isAlive()
                        ? "Hades " + boss.getHealth() + "/" + boss.getMaxHealth()
                        : "Kalah";
            }
        }
        return null;
    }

    private List<String> taskNames() {
        return taskThreads.keySet().stream().map(FrameTask::threadName).toList();
    }

    private static ThreadFactory named(String name) {
        return runnable -> {
            Thread thread = new Thread(runnable, name);
            thread.setDaemon(true); // tidak menahan JVM kalau lupa di-close
            return thread;
        };
    }

    /** Menghentikan semua thread task. Dipanggil saat kembali ke menu atau exit. */
    @Override
    public void close() {
        for (ExecutorService thread : taskThreads.values()) {
            thread.shutdownNow();
        }
        for (ExecutorService thread : taskThreads.values()) {
            try {
                if (!thread.awaitTermination(1, TimeUnit.SECONDS)) {
                    log.warn("Thread task tidak berhenti dalam 1 detik");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        log.info("Thread game loop dihentikan");
    }
}