package com.nangorblast.exception;

import com.nangorblast.engine.GameState;

/** Transisi GameState yang tidak diizinkan, misalnya WIN -> PAUSED. */
public class IllegalStateTransitionException extends GameException {

    private static final long serialVersionUID = 1L;

    private final GameState from;
    private final GameState to;

    public IllegalStateTransitionException(GameState from, GameState to) {
        super("Transisi state tidak valid: " + from + " -> " + to);
        this.from = from;
        this.to = to;
    }

    public GameState getFrom() {
        return from;
    }

    public GameState getTo() {
        return to;
    }
}
