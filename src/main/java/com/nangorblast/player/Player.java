package com.nangorblast.player;

import com.nangorblast.bomb.Bomb;
import com.nangorblast.bomb.BombFactory;
import com.nangorblast.bomb.BombManager;
import com.nangorblast.bomb.BombType;
import com.nangorblast.common.Damageable;
import com.nangorblast.common.Direction;
import com.nangorblast.common.Entity;
import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.common.Renderable;
import com.nangorblast.common.Tickable;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.engine.GameContext;
import com.nangorblast.exception.BombPlacementException;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

public class Player extends Entity implements Damageable, Tickable, Renderable {
    private static final int MAX_LIVES = 5;
    private static final int MAX_BOMB_CAPACITY = 3;
    private static final int MAX_BLAST_RANGE = 5;
    private static final double MAX_SPEED_BONUS = 1.0;
    private static final double INVULNERABLE_DURATION = 1.5;
    private static final double BASE_SPEED = 4.0;

    private int lives = 3;
    private int bombCapacity = 1;
    private int activeBombs = 0;
    private int blastRange = 1;
    private double speed = BASE_SPEED;
    private double speedBonus = 0.0;
    private double invulnerableLeft = 0.0;
    private double moveCooldown = 0.0;
    private boolean remoteUnlocked = false;
    private boolean needsRespawn = false;
    private BombType selectedBomb = BombType.NORMAL;
    private Position spawnPoint;

    public Player(Position spawn) {
        super(spawn);
        this.spawnPoint = spawn;
    }

    public void move(Direction d, GameContext ctx) {
        if (moveCooldown > 0) {
            return;
        }
        Position target = position.translate(d);
        // B02 Bomb Kick: jalan ke tile yang ada bomb = menendang bomb itu, Player tetap di tempat.
        if (BombManager.hasBombAt(ctx, target)) {
            if (BombManager.kickBombAt(ctx, target, d)) {
                moveCooldown = 1.0 / (speed * (1 + speedBonus));
            }
            return;
        }
        if (!ctx.getMap().isInside(target) || !ctx.getMap().isWalkable(target)
                || BombManager.hasBombAt(ctx, target) || hasAliveEnemyAt(target, ctx)) {
            return;
        }
        position = target;
        moveCooldown = 1.0 / (speed * (1 + speedBonus));
        BombManager.collectPowerUpAt(ctx, position, this);
    }

    public Bomb placeBomb(GameContext ctx) throws BombPlacementException {
        if (activeBombs >= bombCapacity) {
            throw new BombPlacementException("Kapasitas bomb penuh");
        }
        if (BombManager.hasBombAt(ctx, position)) {
            throw new BombPlacementException("Sudah ada bomb pada tile ini");
        }
        Bomb bomb = BombFactory.createBomb(selectedBomb, position, this, blastRange);
        ctx.getBombs().add(bomb);
        activeBombs++;
        return bomb;
    }

    public void selectBomb(BombType type) {
        if (type == BombType.REMOTE && !remoteUnlocked) {
            return;
        }
        selectedBomb = type;
    }

    public void detonate(GameContext ctx) {
        if (!remoteUnlocked) {
            return;
        }
        BombManager.detonateRemoteBombs(ctx, this);
    }

    public void respawn(GameContext ctx) {
        Queue<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>();
        queue.add(spawnPoint);
        visited.add(spawnPoint);

        Position found = null;
        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (isTileFree(current, ctx)) {
                found = current;
                break;
            }
            for (Direction dir : Direction.values()) {
                Position next = current.translate(dir);
                if (ctx.getMap().isInside(next) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        this.position = (found != null) ? found : spawnPoint;
        this.invulnerableLeft = INVULNERABLE_DURATION;
        this.moveCooldown = 0.0;
    }

    @Override
    public void takeDamage(int amount) {
        if (invulnerableLeft > 0 || !isAlive()) {
            return;
        }
        lives--;
        if (lives > 0) {
            needsRespawn = true;
        }
    }

    @Override
    public boolean isAlive() {
        return lives > 0;
    }

    @Override
    public void update(double dtSeconds, GameContext ctx) {
        if (moveCooldown > 0) {
            moveCooldown = Math.max(0.0, moveCooldown - dtSeconds);
        }
        if (invulnerableLeft > 0) {
            invulnerableLeft = Math.max(0.0, invulnerableLeft - dtSeconds);
        }
        if (needsRespawn) {
            respawn(ctx);
            needsRespawn = false;
        }
    }

    public void onBombFinished() {
        activeBombs = Math.max(0, activeBombs - 1);
    }

    public void addBombCapacity() {
        bombCapacity = Math.min(bombCapacity + 1, MAX_BOMB_CAPACITY);
    }

    public void addBlastRange() {
        blastRange = Math.min(blastRange + 1, MAX_BLAST_RANGE);
    }

    public void addSpeedBonus() {
        speedBonus = Math.min(speedBonus + 0.5, MAX_SPEED_BONUS);
    }

    public void unlockRemote() {
        remoteUnlocked = true;
        selectedBomb = BombType.REMOTE;
    }

    public void addLife() {
        lives = Math.min(lives + 1, MAX_LIVES);
    }

    public int getLives() {
        return lives;
    }

    public int getBombCapacity() {
        return bombCapacity;
    }

    public int getActiveBombs() {
        return activeBombs;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public BombType getSelectedBomb() {
        return selectedBomb;
    }

    public boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }

    public boolean isInvulnerable() {
        return invulnerableLeft > 0;
    }

    @Override
    public char getSymbol() {
        return 'P';
    }

    @Override
    public RenderLayer getLayer() {
        return RenderLayer.PLAYER;
    }

    private boolean isTileFree(Position pos, GameContext ctx) {
        return ctx.getMap().isInside(pos) && ctx.getMap().isWalkable(pos)
                && !BombManager.hasBombAt(ctx, pos) && !hasAliveEnemyAt(pos, ctx);
    }

    private boolean hasAliveEnemyAt(Position pos, GameContext ctx) {
        if (ctx.getEnemies() == null) {
            return false;
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy.isAlive() && enemy.getPosition().equals(pos)) {
                return true;
            }
        }
        return false;
    }
}