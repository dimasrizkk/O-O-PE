package com.nangorblast.exception;

/** File konfigurasi tidak dapat dibaca atau berisi nilai tidak valid. */
public class ConfigException extends GameException {

    private static final long serialVersionUID = 1L;

    public ConfigException(String message) {
        super(message);
    }

    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
