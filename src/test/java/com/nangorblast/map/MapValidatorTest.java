package com.nangorblast.map;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapValidatorTest {

    private final MapLoader loader = new MapLoader();
    private final MapValidator validator = new MapValidator();

    private String errorOf(String testMap) {
        GameMap map = loader.load(Path.of("src/test/resources/maps/" + testMap));
        return assertThrows(InvalidMapException.class, () -> validator.validate(map)).getMessage();
    }

    @Test
    void mapRedMountainValid() {
        GameMap map = loader.load(Path.of("config/maps/red_mountain.txt"));
        assertDoesNotThrow(() -> validator.validate(map));
    }

    @Test
    void menolakMapTanpaExit() {
        assertTrue(errorOf("tanpa_exit.txt").contains("pintu keluar harus 1"));
    }

    @Test
    void menolakExitYangTidakBisaDicapai() {
        assertTrue(errorOf("exit_tertutup.txt").contains("tidak bisa dicapai"));
    }

    @Test
    void menolakJumlahEnemyYangSalah() {
        assertTrue(errorOf("enemy_kebanyakan.txt").contains("ditemukan 6"));
    }
}
