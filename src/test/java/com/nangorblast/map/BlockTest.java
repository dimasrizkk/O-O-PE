package com.nangorblast.map;

import com.nangorblast.common.Position;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockTest {

    @Test
    void destructibleBlockBisaDihancurkanLaluDilewati() {
        Block block = new DestructibleBlock(new Position(4, 1));
        assertFalse(block.isWalkable());
        assertTrue(block.destroy());
        assertTrue(block.isWalkable());
        assertFalse(block.blocksExplosion());
    }

    @Test
    void indestructibleBlockKebalLedakan() {
        Block block = new IndestructibleBlock(new Position(0, 0));
        assertFalse(block.destroy());
        assertFalse(block.isWalkable());
        assertTrue(block.blocksExplosion());
    }

    @Test
    void restartMengembalikanBlockDanLava() {
        GameMap map = new MapLoader().load(Path.of("config/maps/red_mountain.txt"));
        Block block = (Block) map.getTile(new Position(4, 1));
        LavaTile lava = (LavaTile) map.getTile(new Position(8, 1));
        block.destroy();
        lava.advance(4.0);

        map.reset();

        assertTrue(block.isActive());
        assertEquals(LavaState.DORMANT, lava.getState());
    }
}
