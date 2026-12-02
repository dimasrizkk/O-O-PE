package com.nangorblast.explosion;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.map.Block;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Utility murni untuk menghitung ExplosionArea. Tidak mengubah map.
 * Penghancuran block dilakukan BombManager berdasarkan hasilnya.
 */
public final class ExplosionCalculator {
    private ExplosionCalculator() { }

    /**
     * @param range            jangkauan dari bomb.getBlastRange()
     * @param breaksReinforced bomb.breaksReinforced() (hanya Pumped Bomb)
     *                         [PERUBAHAN diagram: parameter ke-4 ditambah]
     */
    public static ExplosionArea compute(GameMap map, Position center, int range, boolean breaksReinforced) {
        if (map == null) {
            throw new IllegalArgumentException("Map tidak boleh null");
        }
        if (center == null) {
            throw new IllegalArgumentException("Posisi pusat tidak boleh null");
        }
        if (range < 0) {
            throw new IllegalArgumentException("Jangkauan ledakan tidak boleh negatif");
        }

        Set<Position> tiles = new HashSet<>();
        List<Position> blocks = new ArrayList<>();
        tiles.add(center);

        for (Direction direction : Direction.values()) {
            for (int distance = 1; distance <= range; distance++) {
                Position position = center.translate(direction, distance);
                if (!map.isInside(position)) {
                    break;
                }

                Tile tile = map.getTile(position);
                if (!tile.blocksExplosion()) {
                    tiles.add(position);
                    continue;
                }

                if (tile instanceof Block block) {
                    if (block.isDestructible()) {
                        blocks.add(position);
                    } else if (breaksReinforced
                            && tile.getClass().getSimpleName().equals("ReinforcedBlock")) {
                        blocks.add(position);
                    }
                }
                break;
            }
        }

        return new ExplosionArea(tiles, blocks);
    }
}