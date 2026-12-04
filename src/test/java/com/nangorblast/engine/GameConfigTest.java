package com.nangorblast.engine;

import com.nangorblast.engine.input.GameAction;
import com.nangorblast.exception.ConfigException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GameConfigTest {

    @TempDir
    Path dir;

    @Test
    void missingFileUsesDefaults() {
        GameConfig config = GameConfig.load(dir.resolve("tidak-ada.properties"));
        assertEquals(300, config.timerSeconds());
        assertEquals('W', config.keyFor(GameAction.MOVE_UP));
    }

    @Test
    void projectConfigIsValid() {
        GameConfig config = GameConfig.load(GameConfig.DEFAULT_PATH);
        assertEquals(300, config.timerSeconds());
        assertEquals('B', config.keyFor(GameAction.PLACE_BOMB));
    }

    @Test
    void readsCustomValuesCaseInsensitive() throws IOException {
        // K bawaannya tombol kick (B02), jadi kick dipindah supaya tidak dobel dengan key.down
        GameConfig config = GameConfig.load(write("game.timer.seconds=120\nkey.up=i\nkey.down=k\nkey.kick=x\n"));
        assertEquals(120, config.timerSeconds());
        assertEquals('I', config.keyFor(GameAction.MOVE_UP));
        assertEquals('X', config.keyFor(GameAction.KICK));
    }

    @Test
    void rejectsNonNumericTimer() throws IOException {
        Path file = write("game.timer.seconds=lama\n");
        assertThrows(ConfigException.class, () -> GameConfig.load(file));
    }

    @Test
    void rejectsDuplicateKeys() throws IOException {
        Path file = write("key.up=B\n");
        assertThrows(ConfigException.class, () -> GameConfig.load(file));
    }

    private Path write(String content) throws IOException {
        Path file = dir.resolve("game.properties");
        Files.writeString(file, content);
        return file;
    }
}
