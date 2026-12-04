package com.nangorblast.engine.loop;

import com.nangorblast.bomb.Bomb;
import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.enemy.Boss;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.enemy.NormalEnemy;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.explosion.Explosion;
import com.nangorblast.map.GameMap;
import com.nangorblast.powerup.PowerUp;
import com.nangorblast.ui.SymbolTheme;

import java.util.ArrayList;
import java.util.List;

/**
 * Menyalin kondisi {@link GameContext} menjadi {@link GameSnapshot} untuk satu
 * frame. Harus dipanggil saat world lock dipegang; hasilnya boleh digambar
 * tanpa lock.
 */
public final class SnapshotBuilder {

    private SnapshotBuilder() {
    }

    public static GameSnapshot build(GameContext ctx, GameSnapshot.Hud hud) {
        GameMap map = ctx.getCurrentMap();
        if (map == null) {
            throw new IllegalStateException("Map belum dimuat; panggil GameInitializer dulu");
        }

        char[][] tiles = new char[GameMap.HEIGHT][GameMap.WIDTH];
        for (int y = 0; y < GameMap.HEIGHT; y++) {
            for (int x = 0; x < GameMap.WIDTH; x++) {
                tiles[y][x] = map.getTile(new Position(x, y)).getSymbol();
            }
        }

        List<GameSnapshot.RenderItem> items = new ArrayList<>();
        List<GameSnapshot.TauntBubble> taunts = new ArrayList<>();
        for (PowerUp powerUp : ctx.getPowerUps()) {
            if (powerUp.isActive()) {
                items.add(GameSnapshot.RenderItem.of(powerUp));
            }
        }
        for (Bomb bomb : ctx.getBombs()) {
            items.add(GameSnapshot.RenderItem.of(bomb));
        }
        for (Enemy enemy : ctx.getEnemies()) {
            if (!enemy.isAlive()) {
                continue;
            }
            items.add(GameSnapshot.RenderItem.of(enemy));
            if (enemy instanceof NormalEnemy normal && normal.getCurrentTaunt() != null) {
                taunts.add(new GameSnapshot.TauntBubble(normal.getPosition(), normal.getCurrentTaunt()));
            }
            if (enemy instanceof Boss boss) {
                items.addAll(boss.getWarningRenderItems());
                items.addAll(boss.getAttackRenderItems());
            }
        }
        if (ctx.getPlayer() != null && ctx.getPlayer().isAlive()) {
            items.add(playerItem(ctx));
        }
        for (Explosion explosion : ctx.getExplosions()) {
            if (explosion.isActive()) {
                for (Position p : explosion.getArea().tiles()) {
                    items.add(new GameSnapshot.RenderItem(p, '*', RenderLayer.EXPLOSION));
                }
            }
        }

        return new GameSnapshot(GameMap.WIDTH, GameMap.HEIGHT, tiles, items, hud, taunts);
    }

    /** Player biasa ('P'), atau pose kaki terangkat ('>' / '<') sesaat setelah menendang bomb (B02). */
    private static GameSnapshot.RenderItem playerItem(GameContext ctx) {
        GameSnapshot.RenderItem item = GameSnapshot.RenderItem.of(ctx.getPlayer());
        Direction kick = ctx.getKickPoseDirection();
        if (kick == null) {
            return item;
        }
        char pose = kick == Direction.LEFT ? SymbolTheme.PLAYER_KICK_LEFT : SymbolTheme.PLAYER_KICK_RIGHT;
        return new GameSnapshot.RenderItem(item.position(), pose, item.layer());
    }
}
