package com.nangorblast.exception;

/**
 * Akar hierarki exception Nangor Blast. Unchecked supaya tidak mengotori
 * signature game loop, tetapi tetap ditangkap di batas yang jelas
 * (Main, GameEngine).
 */
public abstract class GameException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected GameException(String message) {
        super(message);
    }

    protected GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
