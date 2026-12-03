package com.nangorblast.exception;

/** Game loop tidak dapat melanjutkan frame, misal salah satu task frame melempar exception. */
public class GameLoopException extends GameException {

    private static final long serialVersionUID = 1L;

    public GameLoopException(String message, Throwable cause) {
        super(message, cause);
    }
}
