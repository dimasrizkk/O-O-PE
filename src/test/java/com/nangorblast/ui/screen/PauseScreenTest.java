package com.nangorblast.ui.screen;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PauseScreenTest {

    @Test
    void numberKeysMapToChoices() {
        assertEquals(Optional.of(PauseScreen.Choice.RESUME), PauseScreen.parse(key('1'), 'P'));
        assertEquals(Optional.of(PauseScreen.Choice.RESTART), PauseScreen.parse(key('2'), 'P'));
        assertEquals(Optional.of(PauseScreen.Choice.MENU), PauseScreen.parse(key('3'), 'P'));
    }

    @Test
    void pauseKeyOrEscapeResumes() {
        assertEquals(Optional.of(PauseScreen.Choice.RESUME), PauseScreen.parse(key('p'), 'P'));
        assertEquals(Optional.of(PauseScreen.Choice.RESUME), PauseScreen.parse(new KeyStroke(KeyType.Escape), 'P'));
    }

    @Test
    void otherKeysAreRejected() {
        assertTrue(PauseScreen.parse(key('x'), 'P').isEmpty());
        assertTrue(PauseScreen.parse(new KeyStroke(KeyType.Enter), 'P').isEmpty());
    }

    private static KeyStroke key(char c) {
        return new KeyStroke(c, false, false);
    }
}
