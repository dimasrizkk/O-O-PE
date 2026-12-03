package com.nangorblast.engine.loop;

import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.map.GameMap;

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
        // SEMENTARA: tampilkan titik spawn sampai entitas Player/Enemy/Hades dari tim
        // terdaftar di GameContext. Setelah itu ganti dengan RenderItem.of(entitas).
        addMarkers(items, map, 'E', RenderLayer.ENEMY);
        addMarkers(items, map, 'B', RenderLayer.ENEMY);
        addMarkers(items, map, 'P', RenderLayer.PLAYER);

        return new GameSnapshot(GameMap.WIDTH, GameMap.HEIGHT, tiles, items, hud);
    }

    private static void addMarkers(List<GameSnapshot.RenderItem> items, GameMap map,
                                   char symbol, RenderLayer layer) {
        for (Position p : map.getMarkers(symbol)) {
            items.add(new GameSnapshot.RenderItem(p, symbol, layer));
        }
    }
}
