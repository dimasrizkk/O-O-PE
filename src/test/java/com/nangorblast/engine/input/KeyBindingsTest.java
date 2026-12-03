package com.nangorblast.engine.input;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.nangorblast.common.Direction;
import com.nangorblast.engine.GameConfig;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KeyBindingsTest {

    private final KeyBindings bindings = new KeyBindings(GameConfig.defaults());

    private static KeyStroke key(char c) {
        return new KeyStroke(c, false, false);
    }

    @Test
    void lettersMapToCommandsIgnoringCase() {
        assertEquals(Optional.of(new MoveCommand(Direction.UP)), bindings.commandFor(key('w')));
        assertEquals(Optional.of(new MoveCommand(Direction.RIGHT)), bindings.commandFor(key('D')));
        assertEquals(Optional.of(new PlaceBombCommand()), bindings.commandFor(key('b')));
        assertEquals(Optional.of(new SelectBombTypeCommand(SelectBombTypeCommand.Type.PUMPED)),
                bindings.commandFor(key('e')));
        assertEquals(Optional.of(new DetonateCommand()), bindings.commandFor(key('q')));
        assertEquals(Optional.of(new PauseCommand()), bindings.commandFor(key('p')));
    }

    @Test
    void escapeAlsoPauses() {
        assertEquals(Optional.of(new PauseCommand()), bindings.commandFor(new KeyStroke(KeyType.Escape)));
    }

    @Test
    void unknownKeysAreIgnored() {
        assertEquals(Optional.empty(), bindings.commandFor(key('z')));
        assertEquals(Optional.empty(), bindings.commandFor(new KeyStroke(KeyType.Enter)));
    }
}
