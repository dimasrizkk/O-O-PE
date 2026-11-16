package com.nangorblast;

import com.googlecode.lanterna.TerminalPosition;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * Entry point. Untuk sementara hanya smoke test Lanterna + logging;
 * akan diganti dengan GameEngine.run() pada tahap berikutnya.
 */
public final class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) {
        Thread.currentThread().setName("game-loop");
        log.info("Nangor Blast starting");

        try (Screen screen = new DefaultTerminalFactory().createScreen()) {
            screen.startScreen();
            screen.setCursorPosition(null);
            screen.newTextGraphics().putString(new TerminalPosition(2, 1), "NANGOR BLAST");
            screen.newTextGraphics().putString(new TerminalPosition(2, 3), "Engine skeleton OK. Tekan tombol apa saja untuk keluar.");
            screen.refresh();
            screen.readInput();
        } catch (IOException e) {
            log.error("Terminal gagal diinisialisasi", e);
            System.err.println("Gagal membuka terminal: " + e.getMessage());
            System.exit(1);
        }

        log.info("Nangor Blast stopped");
    }
}
