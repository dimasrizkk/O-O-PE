package com.nangorblast.engine;

import com.nangorblast.engine.input.GameAction;
import com.nangorblast.exception.ConfigException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Konfigurasi permainan dari config/game.properties. Semua nilai divalidasi
 * saat dimuat, sehingga kesalahan konfigurasi terlihat sebelum game dimulai.
 */
public final class GameConfig {

    private static final Logger log = LoggerFactory.getLogger(GameConfig.class);

    public static final Path DEFAULT_PATH = Path.of("config", "game.properties");

    private final Properties props;
    private final Map<GameAction, Character> keyBindings = new EnumMap<>(GameAction.class);

    private GameConfig(Properties props) {
        this.props = props;
        validate();
    }

    /** Konfigurasi bawaan tanpa file. */
    public static GameConfig defaults() {
        return new GameConfig(new Properties());
    }

    /**
     * Memuat konfigurasi dari file. File yang tidak ada bukan error: nilai bawaan dipakai.
     *
     * @throws ConfigException jika file tidak dapat dibaca atau ada nilai yang tidak valid
     */
    public static GameConfig load(Path path) {
        Properties props = new Properties();
        if (Files.notExists(path)) {
            log.warn("File konfigurasi {} tidak ditemukan, memakai nilai bawaan", path);
            return new GameConfig(props);
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException e) {
            throw new ConfigException("Gagal membaca " + path, e);
        }
        log.info("Konfigurasi dimuat dari {}", path);
        return new GameConfig(props);
    }

    /** Waktu permainan awal dalam detik (F00.2: 300). */
    public int timerSeconds() {
        return positiveInt("game.timer.seconds", 300);
    }

    /** Durasi satu frame game loop dalam milidetik. */
    public int frameMillis() {
        return positiveInt("loop.frameMillis", 50);
    }

    public Path mapFile() {
        return Path.of(props.getProperty("map.file", "config/maps/red_mountain.txt").trim());
    }

    /** Tombol (huruf kapital) untuk aksi tertentu. */
    public char keyFor(GameAction action) {
        return keyBindings.get(action);
    }

    private void validate() {
        timerSeconds();
        frameMillis();
        Map<Character, GameAction> used = new HashMap<>();
        for (GameAction action : GameAction.values()) {
            char key = parseKey(action);
            GameAction clash = used.put(key, action);
            if (clash != null) {
                throw new ConfigException("Tombol '" + key + "' dipakai untuk " + clash + " dan " + action);
            }
            keyBindings.put(action, key);
        }
    }

    private char parseKey(GameAction action) {
        String raw = props.getProperty(action.configKey());
        if (raw == null) {
            return action.defaultKey();
        }
        String value = raw.trim();
        if (value.length() != 1 || !Character.isLetterOrDigit(value.charAt(0))) {
            throw new ConfigException(action.configKey() + " harus satu huruf/angka, ditemukan '" + raw + "'");
        }
        return Character.toUpperCase(value.charAt(0));
    }

    private int positiveInt(String key, int defaultValue) {
        String raw = props.getProperty(key);
        if (raw == null) {
            return defaultValue;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            if (value <= 0) {
                throw new ConfigException(key + " harus lebih dari 0, ditemukan " + value);
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ConfigException(key + " harus berupa angka, ditemukan '" + raw + "'", e);
        }
    }
}
