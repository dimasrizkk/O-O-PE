package com.nangorblast.map;

import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;

/**
 * Penghalang pada map. Selama masih berdiri, block tidak bisa diinjak dan
 * menahan ledakan. Setelah hancur, block berperilaku seperti lantai.
 */
public abstract class Block extends Tile {
    private volatile boolean active = true;

    protected Block(Position position) {
        super(position);
    }

    public boolean isActive() {
        return active;
    }

    public abstract boolean isDestructible();

    protected abstract char activeSymbol();

    /** Menghancurkan block. Mengembalikan true kalau block benar-benar hancur. */
    public boolean destroy() {
        if (!active || !isDestructible()) {
            return false;
        }
        active = false;
        return true;
    }

    /** Dipanggil saat restart (F00.4): block kembali berdiri. */
    public void restore() {
        active = true;
    }

    @Override public boolean isWalkable() { return !active; }
    @Override public boolean blocksExplosion() { return active; }
    @Override public char getSymbol() { return active ? activeSymbol() : '.'; }
    @Override public RenderLayer getLayer() { return active ? RenderLayer.BLOCK : RenderLayer.TILE; }
}
