package com.nangorblast.exception;

/** Permainan gagal diinisialisasi, misalnya map tidak valid (F00.3). */
public class GameInitException extends GameException {

    private static final long serialVersionUID = 1L;

    public GameInitException(String message) {
        super(message);
    }

    public GameInitException(String message, Throwable cause) {
        super(message, cause);
    }
}
