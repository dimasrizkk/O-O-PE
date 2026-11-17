package com.nangorblast.ui;

import com.googlecode.lanterna.SGR;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Pembungkus tipis Lanterna {@link Screen}. Satu-satunya kelas yang membuka
 * dan menutup terminal; kelas UI lain hanya memakai method di sini.
 */
public final class ScreenManager implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(ScreenManager.class);

    public static final int COLUMNS = 90;
    public static final int ROWS = 30;

    private final Screen screen;

    private ScreenManager(Screen screen) {
        this.screen = screen;
    }

    /**
     * Membuka terminal. Lanterna 3.1 tidak mendukung konsol Windows (cmd/PowerShell),
     * jadi di Windows selalu dipakai jendela terminal emulator bawaan Lanterna.
     * Di Linux/macOS dipakai terminal tempat program dijalankan.
     */
    public static ScreenManager open() throws IOException {
        DefaultTerminalFactory factory = new DefaultTerminalFactory()
                .setInitialTerminalSize(new TerminalSize(COLUMNS, ROWS))
                .setTerminalEmulatorTitle("Nangor Blast");
        Terminal terminal = isWindows() ? factory.createTerminalEmulator() : factory.createTerminal();
        Screen screen = new TerminalScreen(terminal);
        screen.startScreen();
        screen.setCursorPosition(null);
        log.info("Terminal dibuka: {}", screen.getTerminalSize());
        return new ScreenManager(screen);
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("windows");
    }

    public TextGraphics graphics() {
        return screen.newTextGraphics();
    }

    public void clear() {
        screen.doResizeIfNecessary();
        screen.clear();
    }

    public void refresh() throws IOException {
        screen.refresh();
    }

    /** Menunggu sampai ada tombol ditekan. */
    public KeyStroke readKey() throws IOException {
        return screen.readInput();
    }

    /** Tombol berikutnya tanpa menunggu, atau null jika tidak ada. */
    public KeyStroke pollKey() throws IOException {
        return screen.pollInput();
    }

    /** Menampilkan halaman teks sederhana. Baris yang diawali "# " ditebalkan sebagai judul. */
    public void showLines(List<String> lines, String footer) throws IOException {
        clear();
        TextGraphics tg = graphics();
        int row = 1;
        for (String line : lines) {
            if (line.startsWith("# ")) {
                tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
                tg.enableModifiers(SGR.BOLD);
                tg.putString(2, row++, line.substring(2));
                tg.disableModifiers(SGR.BOLD);
                tg.setForegroundColor(TextColor.ANSI.DEFAULT);
            } else {
                tg.putString(2, row++, line);
            }
        }
        if (footer != null) {
            tg.setForegroundColor(TextColor.ANSI.BLACK_BRIGHT);
            tg.putString(2, row + 1, footer);
        }
        refresh();
    }

    /** {@link #showLines} lalu menunggu satu tombol. */
    public KeyStroke showAndWait(List<String> lines, String footer) throws IOException {
        showLines(lines, footer);
        return readKey();
    }

    @Override
    public void close() throws IOException {
        screen.close();
        log.info("Terminal ditutup");
    }
}
