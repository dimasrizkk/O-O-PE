package com.nangorblast.map;

import com.nangorblast.common.Position;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameMapTest {
    private final GameMap map = new MapLoader().load(Path.of("config/maps/red_mountain.txt"));

    @Test
    void remoteDetonatorAdaDiSatuDestructibleBlock() {
        Position pos = map.getRemoteDetonatorPosition();
        assertNotNull(pos);
        DestructibleBlock block = (DestructibleBlock) map.getTile(pos);
        assertTrue(block.hidesRemoteDetonator());
        long jumlah = map.getTilesOfType(DestructibleBlock.class).stream()
                .filter(DestructibleBlock::hidesRemoteDetonator).count();
        assertEquals(1L, jumlah);
    }

    @Test
    void posisiRemoteDetonatorTetapSetiapDimuat() {
        GameMap lagi = new MapLoader().load(Path.of("config/maps/red_mountain.txt"));
        assertEquals(map.getRemoteDetonatorPosition(), lagi.getRemoteDetonatorPosition());
    }

    @Test
    void lavaBerbahayaHanyaSaatErupting() {
        Position pos = new Position(8, 1);
        LavaTile lava = (LavaTile) map.getTile(pos);
        assertFalse(map.isLavaDangerous(pos));
        lava.advance(4.1); // DORMANT 3 detik + WARNING 1 detik
        assertTrue(map.isLavaDangerous(pos));
        assertFalse(map.isLavaDangerous(new Position(1, 1)));
        assertFalse(map.isLavaDangerous(new Position(-1, 0)));
    }

    @Test
    void semuaLavaErupsiBarengan() {
        map.updateLava(3.1); // lewat dormant 3 detik + warning 1 detik
        map.updateLava(1.0);
        for (LavaTile lava : map.getTilesOfType(LavaTile.class)) {
            assertEquals(LavaState.ERUPTING, lava.getState());
        }
    }
}
