package com.nangorblast.engine.input;

/**
 * Aksi yang dapat dipicu pemain saat PLAYING. Tombolnya dibaca dari
 * config/game.properties lewat {@link #configKey()}, dengan {@link #defaultKey()}
 * sebagai cadangan.
 */
public enum GameAction {
    MOVE_UP("key.up", 'W', "Gerak ke atas"),
    MOVE_DOWN("key.down", 'S', "Gerak ke bawah"),
    MOVE_LEFT("key.left", 'A', "Gerak ke kiri"),
    MOVE_RIGHT("key.right", 'D', "Gerak ke kanan"),
    PLACE_BOMB("key.placeBomb", 'B', "Pasang bomb"),
    SELECT_NORMAL("key.selectNormal", 'N', "Pilih Normal Bomb"),
    SELECT_PUMPED("key.selectPumped", 'E', "Pilih Pumped Bomb"),
    SELECT_REMOTE("key.selectRemote", 'R', "Pilih Remote Bomb"),
    DETONATE("key.detonate", 'Q', "Ledakkan semua Remote Bomb"),
    KICK("key.kick", 'K', "Tendang bomb (tekan K lalu W/A/S/D)"),
    PAUSE("key.pause", 'P', "Pause");

    private final String configKey;
    private final char defaultKey;
    private final String description;

    GameAction(String configKey, char defaultKey, String description) {
        this.configKey = configKey;
        this.defaultKey = defaultKey;
        this.description = description;
    }

    public String configKey() {
        return configKey;
    }

    public char defaultKey() {
        return defaultKey;
    }

    public String description() {
        return description;
    }
}