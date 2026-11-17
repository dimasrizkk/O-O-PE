package com.nangorblast.ui.screen;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMenuScreenTest {

    @Test
    void mapsNumberKeysToChoices() {
        assertEquals(Optional.of(MainMenuScreen.Choice.START), MainMenuScreen.parse(key('1')));
        assertEquals(Optional.of(MainMenuScreen.Choice.HOW_TO_PLAY), MainMenuScreen.parse(key('2')));
        assertEquals(Optional.of(MainMenuScreen.Choice.EXIT), MainMenuScreen.parse(key('3')));
    }

    @Test
    void rejectsOtherKeys() {
        assertTrue(MainMenuScreen.parse(key('x')).isEmpty());
        assertTrue(MainMenuScreen.parse(key('4')).isEmpty());
        assertTrue(MainMenuScreen.parse(new KeyStroke(KeyType.Enter)).isEmpty());
    }

    private static KeyStroke key(char c) {
        return new KeyStroke(c, false, false);
    }
}
