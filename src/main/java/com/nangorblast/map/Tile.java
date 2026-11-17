package com.nangorblast.map;

import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.common.Renderable;

/**
 * Satu kotak pada grid map. Setiap jenis kotak wajib menjawab apakah bisa
 * diinjak, apakah menahan ledakan, dan simbol apa yang ditampilkan.
 */
public abstract class Tile implements Renderable {
    private final Position position;

    protected Tile(Position position) {
        this.position = position;
    }

    @Override
    public Position getPosition() {
        return position;
    }

    @Override
    public RenderLayer getLayer() {
        return RenderLayer.TILE;
    }

    public abstract boolean isWalkable();

    public abstract boolean blocksExplosion();

    @Override
    public abstract char getSymbol();
}
