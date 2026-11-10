package model.map;

import model.Position;

public class ExitTile extends Tile {
    public ExitTile(Position position) {
        super(position);
    }

    @Override public boolean isWalkable() { return true; }
    @Override public boolean blocksExplosion() { return false; }
    @Override public char getSymbol() { return 'X'; }
}
