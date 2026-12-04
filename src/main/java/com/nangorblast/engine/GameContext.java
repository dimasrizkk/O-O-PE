package com.nangorblast.engine;

import com.nangorblast.bomb.Bomb;
import com.nangorblast.common.Direction;
import com.nangorblast.enemy.BossPhaseManager;
import com.nangorblast.enemy.DifficultyStrategy;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.explosion.Explosion;
import com.nangorblast.map.GameMap;
import com.nangorblast.player.Player;
import com.nangorblast.powerup.PowerUp;

import java.util.ArrayList;
import java.util.List;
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
    private DifficultyStrategy difficulty = DifficultyStrategy.Level.NORMAL;
    private BossPhaseManager bossPhaseManager;

    // entitas F00.1, semua list diakses di dalam withLock
    private Player player;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Bomb> bombs = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    /** B02 Bomb Kick: tombol kick sudah ditekan, arah berikutnya dipakai untuk menendang. */
    private boolean kickArmed;
    /** B02 Bomb Kick: sisa waktu pose "habis nendang" (detik) dan arahnya, untuk animasi. */
    private double kickPoseLeft;
    private Direction kickPoseDirection;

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

    // nama pendek yang dipake Player sama BombManager
    public GameMap getMap() {
        return currentMap;
    }

    public DifficultyStrategy getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(DifficultyStrategy difficulty) {
        this.difficulty = difficulty == null ? DifficultyStrategy.Level.NORMAL : difficulty;
    }

    public BossPhaseManager getBossPhaseManager() {
        return bossPhaseManager;
    }

    public void setBossPhaseManager(BossPhaseManager bossPhaseManager) {
        this.bossPhaseManager = bossPhaseManager;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public List<Bomb> getBombs() {
        return bombs;
    }

    public List<Explosion> getExplosions() {
        return explosions;
    }

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

    /** Mengembalikan nilai awal untuk game baru / restart (F00.2, F00.4). */
    public void reset(double initialTimeSeconds) {
        withLock(() -> {
            score = 0;
            remainingTime = initialTimeSeconds;
            bossPhaseManager = null;
            kickArmed = false;
            kickPoseLeft = 0;
            kickPoseDirection = null;
        });
    }

    public boolean isKickArmed() {
        return kickArmed;
    }

    public void setKickArmed(boolean kickArmed) {
        this.kickArmed = kickArmed;
    }

    /** Lama pose "habis nendang" ditampilkan (detik). */
    public static final double KICK_POSE_SECONDS = 0.25;

    /** Dipanggil saat tendangan berhasil: Player tampil mengangkat kaki ke arah {@code dir}. */
    public void startKickPose(Direction dir) {
        kickPoseDirection = dir;
        kickPoseLeft = KICK_POSE_SECONDS;
    }

    /** Mengurangi sisa waktu pose; dipanggil tiap frame. */
    public void tickKickPose(double dtSeconds) {
        if (kickPoseLeft > 0) {
            kickPoseLeft -= dtSeconds;
            if (kickPoseLeft <= 0) {
                kickPoseLeft = 0;
                kickPoseDirection = null;
            }
        }
    }

    /** @return arah tendangan kalau Player sedang dalam pose kick, null kalau tidak */
    public Direction getKickPoseDirection() {
        return kickPoseDirection;
    }
}