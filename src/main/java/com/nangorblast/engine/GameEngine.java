package com.nangorblast.engine;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.nangorblast.engine.loop.SnapshotBuilder;
import com.nangorblast.engine.rules.GameInitializer;
import com.nangorblast.exception.GameInitException;
import com.nangorblast.ui.LanternaRenderer;
import com.nangorblast.ui.Renderer;
import com.nangorblast.ui.ScreenManager;
import com.nangorblast.ui.screen.HowToPlayScreen;
import com.nangorblast.ui.screen.MainMenuScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/**
 * Pengatur alur program: menu utama, How to Play, dan sesi permainan.
 *
 * <p>Tahap sekarang: "Start Game" memuat map lewat {@link GameInitializer} lalu
 * menampilkannya sekali (belum bergerak). Game loop
 * per-frame sesuai flowchart F09.3 menyusul pada tahap berikutnya.
 */
public class GameEngine {

    private static final Logger log = LoggerFactory.getLogger(GameEngine.class);

    private final GameConfig config;
    private final ScreenManager screen;
    private final GameContext context = new GameContext();
    private final Renderer renderer;
    private final MainMenuScreen mainMenu = new MainMenuScreen();
    private final HowToPlayScreen howToPlay;
    private final GameInitializer initializer;

    public GameEngine(GameConfig config, ScreenManager screen) {
        this.config = config;
        this.screen = screen;
        this.renderer = new LanternaRenderer(screen, "NANGOR BLAST - Red Mountain");
        this.howToPlay = new HowToPlayScreen(config);
        this.initializer = new GameInitializer(config.mapFile(), config.timerSeconds());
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

        GameSnapshot snapshot = context.withLockGet(() -> SnapshotBuilder.build(context, initialHud()));
        renderer.setStatusMessage("Map belum bergerak (game loop menyusul). Tekan Esc untuk kembali ke menu.");
        renderer.render(snapshot);
        waitForEscape();

        context.getStateManager().transitionTo(GameState.PAUSED);
        context.getStateManager().transitionTo(GameState.MENU);
    }

    private GameSnapshot.Hud initialHud() {
        return new GameSnapshot.Hud(3, 0, config.timerSeconds(), "Normal", 0, 1, 1, "Hades 8/8");
    }

    private void waitForEscape() throws IOException {
        while (true) {
            KeyStroke key = screen.readKey();
            if (key == null || key.getKeyType() == KeyType.Escape || key.getKeyType() == KeyType.EOF) {
                return;
            }
        }
    }
}
