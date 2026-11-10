package model.map;

import model.Position;

public class FloorTile extends Tile {
    public FloorTile(Position position) {
        super(position);
    }

    @Override public boolean isWalkable() { return true; }
    @Override public boolean blocksExplosion() { return false; }
    @Override public char getSymbol() { return '.'; }
}
