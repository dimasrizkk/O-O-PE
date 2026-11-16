package com.nangorblast.exception;

/** Gagal menggambar ke layar (membungkus IOException dari library terminal). */
public class RenderException extends GameException {

    private static final long serialVersionUID = 1L;

    public RenderException(String message, Throwable cause) {
        super(message, cause);
    }
}
