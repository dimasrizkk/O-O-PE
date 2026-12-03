package com.nangorblast.explosion;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.map.Block;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;

// TODO: tambahkan package/import (GameMap, Tile, Block, Position, Direction) sesuai repo
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * ExplosionCalculator
 *
 * Hanya MENGHITUNG area ledakan; tidak melukai siapa pun dan tidak menghancurkan apa pun.
 * Dipisah dari Explosion supaya mudah dites tanpa game loop dan thread. Isinya method static.
 */
public class ExplosionCalculator {
    /**
     * compute
     *
     * Aturan ledakan: menyebar dari pusat ke 4 arah sejauh range tile.
     *  - Indestructible Block atau tile lain yang blocksExplosion() == true: api berhenti, tile itu tidak ikut.
     *  - Destructible Block yang aktif: block itu akan pecah, api berhenti, tile itu tidak ikut area.
     *  - Selain itu (lantai, lava, bomb lain, power-up): api lewat dan tile ikut area.
     *
     * @param map    peta game
     * @param center tile bomb meledak
     * @param range  jarak ledakan dalam tile
     * @return area ledakan
     */
    public static ExplosionArea compute(GameMap map, Position center, int range) {
        // TODO:
        // 1. tiles = new LinkedHashSet<Position>(); toDestroy = new ArrayList<Position>(); tiles.add(center)
        // 2. Untuk setiap dir di Direction.values():
        //      untuk i = 1 sampai range:
        //        p = center.translate(dir, i)
        //        a. jika !map.isInside(p): break
        //        b. tile = map.getTile(p)
        //        c. jika tile adalah Block yang isActive() dan isDestructible(): toDestroy.add(p); break
        //        d. jika tile.blocksExplosion(): break
        //        e. tiles.add(p)
        // 3. return new ExplosionArea(tiles, toDestroy)
        Set<Position> tiles = new LinkedHashSet<Position>();
        List<Position> toDestroy = new ArrayList<Position>();
        tiles.add(center);

        for(Direction dir : Direction.values()){
            for (int i = 1; i<=range; i++){
                Position p = center.translate(dir, i);
                if(!map.isInside(p)){
                    break;
                }
                Tile tile = map.getTile(p);
                if(tile instanceof Block b && b.isActive() && b.isDestructible()){
                    toDestroy.add(p);
                    break;
                }
                if(tile.blocksExplosion()){
                    break;
                }
                tiles.add(p);
            }
        }
        return new ExplosionArea(tiles, toDestroy);
    }
}