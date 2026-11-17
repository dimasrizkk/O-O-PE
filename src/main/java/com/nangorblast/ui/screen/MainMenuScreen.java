package com.nangorblast.ui.screen;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.nangorblast.ui.ScreenManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Menu utama (F09.1): Start Game, How to Play, Exit. */
public class MainMenuScreen implements UiScreen<MainMenuScreen.Choice> {

    private static final Logger log = LoggerFactory.getLogger(MainMenuScreen.class);

    public enum Choice {
        START('1', "Start Game"),
        HOW_TO_PLAY('2', "How to Play"),
        EXIT('3', "Exit");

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

    @Override
    public Choice show(ScreenManager screen) throws IOException {
        String error = null;
        while (true) {
            screen.showLines(buildLines(error), "Pilih menu dengan menekan angka.");
            KeyStroke key = screen.readKey();
            if (key == null || key.getKeyType() == KeyType.EOF) {
                return Choice.EXIT;
            }
            Optional<Choice> choice = parse(key);
            if (choice.isPresent()) {
                log.debug("Menu dipilih: {}", choice.get());
                return choice.get();
            }
            log.debug("Input menu tidak valid: {}", key);
            error = INVALID_MESSAGE;
        }
    }

    /** Mengubah tombol menjadi pilihan menu; kosong jika tombol tidak dikenali (F09.1.2 no. 6). */
    static Optional<Choice> parse(KeyStroke key) {
        if (key.getKeyType() != KeyType.Character) {
            return Optional.empty();
        }
        char pressed = key.getCharacter();
        for (Choice choice : Choice.values()) {
            if (choice.key() == pressed) {
                return Optional.of(choice);
            }
        }
        return Optional.empty();
    }

    private static List<String> buildLines(String error) {
        List<String> lines = new ArrayList<>(List.of(
                "+----------------------------------+",
                "|           NANGOR BLAST           |",
                "|     Investigasi Nangor Falls     |",
                "+----------------------------------+",
                ""));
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
