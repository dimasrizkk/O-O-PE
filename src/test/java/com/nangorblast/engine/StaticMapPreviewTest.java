package com.nangorblast.engine;

import com.nangorblast.exception.GameInitException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StaticMapPreviewTest {

    private static final GameSnapshot.Hud HUD = new GameSnapshot.Hud(3, 0, 300, "Normal", 0, 1, 1, null);

    @TempDir
    Path dir;

    @Test
    void loadsRedMountain() {
        GameSnapshot snapshot = StaticMapPreview.load(Path.of("config/maps/red_mountain.txt"), HUD);
        assertEquals(14, snapshot.width());
        assertEquals(10, snapshot.height());
        assertEquals('P', snapshot.tileAt(1, 1));
        assertEquals('X', snapshot.tileAt(12, 1));
        assertEquals('B', snapshot.tileAt(9, 7));
    }

    @Test
    void rejectsWrongRowCount() throws IOException {
        Path file = dir.resolve("kecil.txt");
        Files.writeString(file, "##############\n#P..........X#\n");
        assertThrows(GameInitException.class, () -> StaticMapPreview.load(file, HUD));
    }

    @Test
    void rejectsMissingFile() {
        assertThrows(GameInitException.class, () -> StaticMapPreview.load(dir.resolve("tidak-ada.txt"), HUD));
    }
}
