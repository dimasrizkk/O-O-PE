package com.nangorblast.engine;

import com.nangorblast.engine.input.Command;
import com.nangorblast.engine.input.GameAction;
import com.nangorblast.engine.input.InputThread;
import com.nangorblast.engine.input.KeyBindings;
import com.nangorblast.engine.loop.BombMapTask;
import com.nangorblast.engine.loop.EnemyTask;
import com.nangorblast.engine.loop.GameClock;
import com.nangorblast.engine.loop.GameLoop;
import com.nangorblast.engine.loop.PlayerActionTask;
import com.nangorblast.engine.rules.GameInitializer;
import com.nangorblast.engine.rules.GameOverChecker;
import com.nangorblast.exception.GameInitException;
import com.nangorblast.ui.LanternaRenderer;
import com.nangorblast.ui.Renderer;
import com.nangorblast.ui.ScreenManager;
import com.nangorblast.ui.screen.GameOverScreen;
import com.nangorblast.ui.screen.HowToPlayScreen;
import com.nangorblast.ui.screen.MainMenuScreen;
import com.nangorblast.ui.screen.PauseScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Pengatur alur program (Facade): menu utama, How to Play, dan satu sesi
 * permainan (F09.2). Selama PLAYING, {@link GameLoop} berjalan di thread ini
 * ({@code game-loop}) dan {@link InputThread} membaca keyboard. Begitu loop
 * berhenti, engine menampilkan menu pause atau layar game over.
 */
public class GameEngine {

    private static final Logger log = LoggerFactory.getLogger(GameEngine.class);

    private final GameConfig config;
    private final ScreenManager screen;
    private final GameContext context = new GameContext();
    private final Renderer renderer;
    private final MainMenuScreen mainMenu = new MainMenuScreen();
    private final HowToPlayScreen howToPlay;
    private final PauseScreen pauseScreen;
    private final GameInitializer initializer;
    private final KeyBindings keyBindings;

    public GameEngine(GameConfig config, ScreenManager screen) {
        this.config = config;
        this.screen = screen;
        this.renderer = new LanternaRenderer(screen, "NANGOR BLAST - Red Mountain");
        this.howToPlay = new HowToPlayScreen(config);
        this.pauseScreen = new PauseScreen(config.keyFor(GameAction.PAUSE));
        this.initializer = new GameInitializer(config.mapFile(), config.timerSeconds());
        this.keyBindings = new KeyBindings(config);
    }

    /** Loop menu utama sampai pemain memilih Exit (F09.1.2). */
    public void run() throws IOException {
        boolean running = true;
        while (running) {
            switch (mainMenu.show(screen)) {
                case START -> startGame();
                case HOW_TO_PLAY -> howToPlay.show(screen);
                case EXIT -> running = false;
            }
        }
        log.info("Pemain memilih Exit");
    }

    private void startGame() throws IOException {
        try {
            initializer.initialize(context);
        } catch (GameInitException e) {
            // F00.3 no. 7: map tidak valid -> tampilkan pesan, permainan tidak dimulai
            log.error("Inisialisasi gagal", e);
            screen.showAndWait(List.of("# Permainan tidak dapat dimulai", "", e.getMessage()),
                    "Tekan tombol apa saja untuk kembali ke menu.");
            return;
        }

        BlockingQueue<Command> commands = new LinkedBlockingQueue<>();
        InputThread input = new InputThread(screen::pollKey, keyBindings, commands);
        renderer.setStatusMessage(config.keyFor(GameAction.KICK) + "+WASD tendang bomb. Tekan "
                + config.keyFor(GameAction.PAUSE) + " atau Esc untuk pause.");

        try (GameLoop loop = new GameLoop(context, renderer, new GameOverChecker(), new GameClock(),
                config.frameMillis(),
                List.of(new EnemyTask(), new PlayerActionTask(commands), new BombMapTask()))) {
            while (true) {
                GameState end = play(loop, input, commands);
                if (end.isGameOver()) {
                    showGameOver(end);
                    return;
                }
                if (!handlePause()) {
                    return;
                }
            }
        }
    }

    /** Menjalankan loop sampai PAUSED/WIN/LOSE; input hanya dibaca selama loop berjalan. */
    private GameState play(GameLoop loop, InputThread input, BlockingQueue<Command> commands) {
        commands.clear();
        input.start();
        try {
            return loop.run();
        } finally {
            input.stop();
            commands.clear();
        }
    }

    /** @return true jika permainan dilanjutkan (resume/restart), false jika kembali ke menu */
    private boolean handlePause() throws IOException {
        switch (pauseScreen.show(screen)) {
            case RESUME -> {
                context.getStateManager().transitionTo(GameState.PLAYING);
                return true;
            }
            case RESTART -> {
                initializer.restart(context);
                return true;
            }
            default -> {
                context.getStateManager().transitionTo(GameState.MENU);
                return false;
            }
        }
    }

    private void showGameOver(GameState end) throws IOException {
        int score = context.withLockGet(context::getScore);
        int seconds = context.withLockGet(() -> (int) Math.ceil(context.getRemainingTime()));
        log.info("Permainan selesai: {}, skor {}", end, score);
        new GameOverScreen(end, score, seconds).show(screen);
        context.getStateManager().transitionTo(GameState.MENU);
    }
}
