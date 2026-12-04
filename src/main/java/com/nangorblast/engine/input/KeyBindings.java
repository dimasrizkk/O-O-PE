package com.nangorblast.engine.input;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.nangorblast.common.Direction;
import com.nangorblast.engine.GameConfig;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Mengubah tombol menjadi {@link Command} sesuai key binding di
 * config/game.properties. Huruf tidak membedakan besar-kecil; Esc juga berarti pause.
 */
public class KeyBindings {

    private final Map<Character, Command> byKey = new HashMap<>();

    public KeyBindings(GameConfig config) {
        bind(config, GameAction.MOVE_UP, new MoveCommand(Direction.UP));
        bind(config, GameAction.MOVE_DOWN, new MoveCommand(Direction.DOWN));
        bind(config, GameAction.MOVE_LEFT, new MoveCommand(Direction.LEFT));
        bind(config, GameAction.MOVE_RIGHT, new MoveCommand(Direction.RIGHT));
        bind(config, GameAction.PLACE_BOMB, new PlaceBombCommand());
        bind(config, GameAction.SELECT_NORMAL, new SelectBombTypeCommand(SelectBombTypeCommand.Type.NORMAL));
        bind(config, GameAction.SELECT_PUMPED, new SelectBombTypeCommand(SelectBombTypeCommand.Type.PUMPED));
        bind(config, GameAction.SELECT_REMOTE, new SelectBombTypeCommand(SelectBombTypeCommand.Type.REMOTE));
        bind(config, GameAction.DETONATE, new DetonateCommand());
        bind(config, GameAction.KICK, new KickCommand());
        bind(config, GameAction.PAUSE, new PauseCommand());
    }

    private void bind(GameConfig config, GameAction action, Command command) {
        byKey.put(config.keyFor(action), command);
    }

    /** @return command untuk tombol ini, atau kosong jika tombol tidak dipakai */
    public Optional<Command> commandFor(KeyStroke key) {
        if (key.getKeyType() == KeyType.Escape) {
            return Optional.of(new PauseCommand());
        }
        if (key.getKeyType() != KeyType.Character) {
            return Optional.empty();
        }
        return Optional.ofNullable(byKey.get(Character.toUpperCase(key.getCharacter())));
    }
}