package com.nangorblast.map;

import com.nangorblast.common.Position;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MapLoaderTest {

    private final GameMap map = new MapLoader().load(Path.of("config/maps/red_mountain.txt"));

    @Test
    void memuatPosisiSpawnRedMountain() {
        assertEquals(new Position(1, 1), map.getPlayerSpawn());
        assertEquals(5, map.getEnemySpawns().size());
        assertEquals(new Position(9, 7), map.getBossSpawn());
        assertEquals(new Position(12, 1), map.getExit());
    }

    @Test
    void mengubahKarakterJadiTileYangSesuai() {
        assertInstanceOf(IndestructibleBlock.class, map.getTile(new Position(0, 0)));
        assertInstanceOf(DestructibleBlock.class, map.getTile(new Position(4, 1)));
        assertInstanceOf(LavaTile.class, map.getTile(new Position(8, 1)));
        assertInstanceOf(ExitTile.class, map.getTile(new Position(12, 1)));
        assertInstanceOf(FloorTile.class, map.getTile(new Position(1, 1)));
        assertEquals(8, map.getTilesOfType(LavaTile.class).size());
    }

    @Test
    void menolakSimbolYangTidakDikenal() {
        assertThrows(InvalidMapException.class, () -> TileFactory.create('Z', new Position(0, 0)));
    }
}
