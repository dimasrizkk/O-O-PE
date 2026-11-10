package model.map;

import model.Position;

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

    @Override public boolean isWalkable() { return !active; }
    @Override public boolean blocksExplosion() { return active; }
    @Override public char getSymbol() { return active ? activeSymbol() : '.'; }
}
