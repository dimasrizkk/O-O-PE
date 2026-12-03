package com.nangorblast.engine;

import com.nangorblast.map.GameMap;

import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * State permainan bersama yang diakses oleh game-loop, enemy-loop, dan
 * bomb-map-loop.
 *
 * <p><b>Aturan konkurensi:</b> seluruh baca/tulis state dunia (entitas, block,
 * score, timer) dilakukan di dalam {@link #withLock(Runnable)}. Hanya ada SATU
 * lock dunia, sehingga tidak ada urutan lock yang bisa menyebabkan deadlock.
 * Jangan melakukan operasi blocking (sleep, baca input, render) di dalam lock.
 */
public class GameContext {

    private final ReentrantLock worldLock = new ReentrantLock();

    private final GameStateManager stateManager = new GameStateManager();
    private int score;
    private double remainingTime;
    private GameMap currentMap;

    // TODO(integrasi): tambahkan atribut F00.1 ketika kelas tim tersedia:
    //   private Player player;
    //   private final List<Enemy> enemies = new ArrayList<>();
    //   private final List<Bomb> bombs = new ArrayList<>();
    //   private final List<Explosion> explosions = new ArrayList<>();
    //   private final List<Block> blocks = new ArrayList<>();
    //   private final List<PowerUp> powerUps = new ArrayList<>();

    public ReentrantLock getWorldLock() {
        return worldLock;
    }

    /** Menjalankan aksi sambil memegang lock dunia. */
    public void withLock(Runnable action) {
        worldLock.lock();
        try {
            action.run();
        } finally {
            worldLock.unlock();
        }
    }

    /** Menjalankan aksi sambil memegang lock dunia dan mengembalikan hasilnya. */
    public <T> T withLockGet(Supplier<T> action) {
        worldLock.lock();
        try {
            return action.get();
        } finally {
            worldLock.unlock();
        }
    }

    public GameStateManager getStateManager() {
        return stateManager;
    }

    public GameState getGameState() {
        return stateManager.getState();
    }

    public int getScore() {
        return score;
    }

    public void addScore(int amount) {
        score += amount;
    }

    public double getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(double remainingTime) {
        this.remainingTime = remainingTime;
    }

    /** Map yang sedang dimainkan; null sebelum {@code GameInitializer} berjalan. */
    public GameMap getCurrentMap() {
        return currentMap;
    }

    public void setCurrentMap(GameMap currentMap) {
        this.currentMap = currentMap;
    }

    /** Mengembalikan nilai awal untuk game baru / restart (F00.2, F00.4). */
    public void reset(double initialTimeSeconds) {
        withLock(() -> {
            score = 0;
            remainingTime = initialTimeSeconds;
        });
    }
}
