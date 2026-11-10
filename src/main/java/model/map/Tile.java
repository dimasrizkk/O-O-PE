package model.map;

import model.Position;

public abstract class Tile {
    private final Position position;

    protected Tile(Position position) {
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public abstract boolean isWalkable();
    public abstract boolean blocksExplosion();
    public abstract char getSymbol();
}
