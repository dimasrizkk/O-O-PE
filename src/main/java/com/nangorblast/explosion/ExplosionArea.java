package com.nangorblast.explosion;

import com.nangorblast.common.Position;
import java.util.List;
import java.util.Set;

public record ExplosionArea(Set<Position> tiles, List<Position> blocksToDestroy) {
    public boolean contains(Position p) {
        return tiles.contains(p);
    }
}