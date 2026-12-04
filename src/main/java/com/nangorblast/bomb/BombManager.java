package com.nangorblast.bomb;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.engine.GameContext;
import com.nangorblast.explosion.Explosion;
import com.nangorblast.explosion.ExplosionArea;
import com.nangorblast.explosion.ExplosionCalculator;
import com.nangorblast.map.Block;
import com.nangorblast.map.DestructibleBlock;
import com.nangorblast.map.Tile;
import com.nangorblast.player.Player;
import com.nangorblast.powerup.PowerUp;
import com.nangorblast.powerup.PowerUpFactory;
import com.nangorblast.powerup.PowerUpType;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.Random;

public class BombManager {
    private static final Random RANDOM = new Random();
    private static final double DROP_CHANCE = 0.30;

    public static boolean hasBombAt(GameContext ctx, Position p) {
        if (ctx.getBombs() == null) {
            return false;
        }
        for (Bomb b : ctx.getBombs()) {
            if (b.isActive() && b.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }

    /**
     * B02 Bomb Kick: tile yang menghentikan bomb meluncur, yaitu di luar map,
     * tidak bisa diinjak (tembok/block), ada bomb lain, ada enemy hidup, atau ada Player.
     */
    public static boolean isBlockedForBomb(GameContext ctx, Position p) {
        if (!ctx.getMap().isInside(p) || !ctx.getMap().isWalkable(p) || hasBombAt(ctx, p)) {
            return true;
        }
        Player player = ctx.getPlayer();
        if (player != null && player.isAlive() && player.getPosition().equals(p)) {
            return true;
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (enemy.isAlive() && enemy.getPosition().equals(p)) {
                return true;
            }
        }
        return false;
    }

    /**
     * B02 Bomb Kick: menendang bomb aktif di {@code p} ke arah {@code dir}.
     *
     * @return true kalau bomb mulai meluncur
     */
    public static boolean kickBombAt(GameContext ctx, Position p, Direction dir) {
        for (Bomb b : ctx.getBombs()) {
            if (b.isActive() && b.getPosition().equals(p)) {
                return b.kick(dir, ctx);
            }
        }
        return false;
    }

    public static void detonateRemoteBombs(GameContext ctx, Player owner) {
        if (ctx.getBombs() == null) {
            return;
        }
        for (Bomb b : ctx.getBombs()) {
            if (b.isActive() && b.getOwner() == owner && b.isManual()) {
                b.trigger();
            }
        }
    }

    public static void collectPowerUpAt(GameContext ctx, Position p, Player player) {
        if (ctx.getPowerUps() == null) {
            return;
        }
        for (PowerUp pu : ctx.getPowerUps()) {
            if (pu.isActive() && pu.getPosition().equals(p)) {
                pu.collectBy(player);
            }
        }
    }

    public static void update(double dtSeconds, GameContext ctx) {
        for (Bomb b : ctx.getBombs()) {
            b.update(dtSeconds, ctx);
        }
        for (Explosion exp : ctx.getExplosions()) {
            exp.update(dtSeconds, ctx);
        }
        Queue<Bomb> queue = new ArrayDeque<>();
        for (Bomb b : ctx.getBombs()) {
            if (b.readyToExplode()) {
                queue.add(b);
            }
        }
        while (!queue.isEmpty()) {
            Bomb b = queue.poll();
            if (!b.isActive()) {
                continue;
            }

            b.deactivate();
            if (b.getOwner() != null) {
                b.getOwner().onBombFinished();
            }

            ExplosionArea area = ExplosionCalculator.compute(
                    ctx.getMap(), b.getPosition(), b.getBlastRange()
            );
            ctx.getExplosions().add(new Explosion(area, b.bossDamage()));

            for (Position pos : area.blocksToDestroy()) {
                Tile tile = ctx.getMap().getTile(pos);
                if (tile instanceof Block block && block.destroy()) {
                    if (block instanceof DestructibleBlock db && db.hidesRemoteDetonator()) {
                        ctx.getPowerUps().add(PowerUpFactory.create(PowerUpType.REMOTE_DETONATOR, pos));
                    } else {
                        dropPowerUp(ctx, pos);
                    }
                }
            }

            for (Bomb other : ctx.getBombs()) {
                if (other.isActive() && area.contains(other.getPosition())) {
                    other.trigger();
                    queue.add(other);
                }
            }
        }
        Player player = ctx.getPlayer();
        for (Explosion exp : ctx.getExplosions()) {
            if (!exp.isActive()) {
                continue;
            }
            if (player != null) {
                exp.tryHit(player, player.getPosition());
            }
            if (ctx.getEnemies() != null) {
                for (Enemy enemy : ctx.getEnemies()) {
                    exp.tryHit(enemy, enemy.getPosition());
                }
            }
        }

        ctx.getBombs().removeIf(b -> !b.isActive());
        ctx.getExplosions().removeIf(e -> !e.isActive());
        ctx.getPowerUps().removeIf(pu -> !pu.isActive());
    }

    private static void dropPowerUp(GameContext ctx, Position pos) {
        if (RANDOM.nextDouble() < DROP_CHANCE) {
            ctx.getPowerUps().add(PowerUpFactory.createRandom(pos));
        }
    }
}