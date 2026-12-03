package com.nangorblast.explosion;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.map.Block;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Tile;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ExplosionCalculator {
    public static ExplosionArea compute(GameMap map, Position center, int range) {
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