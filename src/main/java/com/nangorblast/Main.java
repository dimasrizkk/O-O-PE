package com.nangorblast;

import com.nangorblast.engine.GameConfig;
import com.nangorblast.engine.GameEngine;
import com.nangorblast.exception.ConfigException;
import com.nangorblast.exception.GameException;
import com.nangorblast.ui.ScreenManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/** Entry point Nangor Blast. */
public final class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) {
        Thread.currentThread().setName("game-loop");
        log.info("Nangor Blast starting");

        GameConfig config;
        try {
            config = GameConfig.load(GameConfig.DEFAULT_PATH);
        } catch (ConfigException e) {
            log.error("Konfigurasi tidak valid", e);
            System.err.println("Konfigurasi tidak valid: " + e.getMessage());
            System.exit(1);
            return;
        }

        int exitCode = 0;
        try (ScreenManager screen = ScreenManager.open()) {
            new GameEngine(config, screen).run();
        } catch (IOException | GameException e) {
            log.error("Permainan berhenti karena error", e);
            exitCode = 1;
        }

        log.info("Nangor Blast stopped");
        if (exitCode != 0) {
            System.err.println("Permainan berhenti karena error, lihat logs/nangor-blast.log");
        }
        // Pastikan thread AWT dari jendela terminal tidak menahan JVM tetap hidup.
        System.exit(exitCode);
    }
}
