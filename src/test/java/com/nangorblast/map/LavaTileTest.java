package com.nangorblast.map;

import com.nangorblast.common.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LavaTileTest {

    private final LavaTile lava = new LavaTile(new Position(8, 1));

    @Test
    void siklusDormantWarningErupting() {
        assertEquals(LavaState.DORMANT, lava.getState());
        lava.advance(3.0);
        assertEquals(LavaState.WARNING, lava.getState());
        assertEquals('!', lava.getSymbol());
        lava.advance(1.0);
        assertEquals(LavaState.ERUPTING, lava.getState());
        assertTrue(lava.isDangerous());
        assertEquals(1, lava.getEruptionCount());
        lava.advance(1.0);
        assertEquals(LavaState.DORMANT, lava.getState());
        assertFalse(lava.isDangerous());
    }

    @Test
    void updateDariGameLoopMemajukanSiklus() {
        lava.update(4.0, null);
        assertEquals(LavaState.ERUPTING, lava.getState());
    }

    @Test
    void resetKembaliKeDormant() {
        lava.advance(4.0);
        lava.reset();
        assertEquals(LavaState.DORMANT, lava.getState());
        assertEquals(0, lava.getEruptionCount());
    }
}
