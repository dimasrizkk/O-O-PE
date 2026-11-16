package com.nangorblast.engine;

import com.nangorblast.exception.IllegalStateTransitionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Pemegang {@link GameState} yang thread-safe dan hanya mengizinkan transisi
 * yang masuk akal (F09.2, F09.4, F09.5).
 *
 * <pre>
 * MENU    -> PLAYING
 * PLAYING -> PAUSED | WIN | LOSE
 * PAUSED  -> PLAYING (resume / restart) | MENU
 * WIN     -> MENU
 * LOSE    -> MENU
 * </pre>
 */
public class GameStateManager {

    private static final Logger log = LoggerFactory.getLogger(GameStateManager.class);

    private static final Map<GameState, EnumSet<GameState>> ALLOWED = new EnumMap<>(GameState.class);

    static {
        ALLOWED.put(GameState.MENU, EnumSet.of(GameState.PLAYING));
        ALLOWED.put(GameState.PLAYING, EnumSet.of(GameState.PAUSED, GameState.WIN, GameState.LOSE));
        ALLOWED.put(GameState.PAUSED, EnumSet.of(GameState.PLAYING, GameState.MENU));
        ALLOWED.put(GameState.WIN, EnumSet.of(GameState.MENU));
        ALLOWED.put(GameState.LOSE, EnumSet.of(GameState.MENU));
    }

    private final AtomicReference<GameState> current = new AtomicReference<>(GameState.MENU);
    private final List<GameStateListener> listeners = new CopyOnWriteArrayList<>();

    public GameState getState() {
        return current.get();
    }

    public boolean is(GameState state) {
        return current.get() == state;
    }

    public static boolean canTransition(GameState from, GameState to) {
        return ALLOWED.get(from).contains(to);
    }

    /**
     * Berpindah ke state baru dan memberi tahu listener.
     *
     * @throws IllegalStateTransitionException jika transisi tidak diizinkan
     */
    public void transitionTo(GameState next) {
        GameState from;
        do {
            from = current.get();
            if (!canTransition(from, next)) {
                throw new IllegalStateTransitionException(from, next);
            }
        } while (!current.compareAndSet(from, next));

        log.info("GameState {} -> {}", from, next);
        for (GameStateListener listener : listeners) {
            listener.onStateChanged(from, next);
        }
    }

    public void addListener(GameStateListener listener) {
        listeners.add(listener);
    }

    public void removeListener(GameStateListener listener) {
        listeners.remove(listener);
    }
}
