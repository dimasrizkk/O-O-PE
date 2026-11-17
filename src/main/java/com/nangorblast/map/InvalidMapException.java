package com.nangorblast.map;

import com.nangorblast.exception.GameInitException;

/** Map tidak valid: bentuk file salah, simbol asing, atau tidak bisa diselesaikan (F00.3). */
public class InvalidMapException extends GameInitException {
    private static final long serialVersionUID = 1L;

    public InvalidMapException(String message) {
        super(message);
    }

    public InvalidMapException(String message, Throwable cause) {
        super(message, cause);
    }
}
