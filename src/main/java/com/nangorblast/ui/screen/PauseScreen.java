package com.nangorblast.ui.screen;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.nangorblast.ui.ScreenManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Menu pause (F09.5): Resume, Restart, atau kembali ke Menu Utama. */
public class PauseScreen implements UiScreen<PauseScreen.Choice> {

    public enum Choice {
        RESUME('1', "Resume"),
        RESTART('2', "Restart"),
        MENU('3', "Kembali ke Menu Utama");

        private final char key;
        private final String label;

        Choice(char key, String label) {
            this.key = key;
            this.label = label;
        }

        public char key() {
            return key;
        }

        public String label() {
            return label;
        }
    }

    static final String INVALID_MESSAGE = "Pilihan tidak valid. Tekan 1, 2, atau 3.";

    private final char pauseKey;

    /** @param pauseKey tombol pause dari konfigurasi; menekannya lagi berarti Resume */
    public PauseScreen(char pauseKey) {
        this.pauseKey = Character.toUpperCase(pauseKey);
    }

    @Override
    public Choice show(ScreenManager screen) throws IOException {
        String error = null;
        while (true) {
            screen.showLines(buildLines(error), "Pilih dengan angka. Esc atau " + pauseKey + " untuk lanjut bermain.");
            KeyStroke key = screen.readKey();
            if (key == null || key.getKeyType() == KeyType.EOF) {
                return Choice.MENU;
            }
            Optional<Choice> choice = parse(key, pauseKey);
            if (choice.isPresent()) {
                return choice.get();
            }
            error = INVALID_MESSAGE;
        }
    }

    /** Mengubah tombol menjadi pilihan; kosong jika tombol tidak dikenali. */
    static Optional<Choice> parse(KeyStroke key, char pauseKey) {
        if (key.getKeyType() == KeyType.Escape) {
            return Optional.of(Choice.RESUME);
        }
        if (key.getKeyType() != KeyType.Character) {
            return Optional.empty();
        }
        char pressed = Character.toUpperCase(key.getCharacter());
        if (pressed == Character.toUpperCase(pauseKey)) {
            return Optional.of(Choice.RESUME);
        }
        for (Choice choice : Choice.values()) {
            if (choice.key() == pressed) {
                return Optional.of(choice);
            }
        }
        return Optional.empty();
    }

    private static List<String> buildLines(String error) {
        List<String> lines = new ArrayList<>(List.of("# PAUSED", "", "Waktu permainan dihentikan.", ""));
        for (Choice choice : Choice.values()) {
            lines.add("  " + choice.key() + ". " + choice.label());
        }
        if (error != null) {
            lines.add("");
            lines.add("# " + error);
        }
        return lines;
    }
}
