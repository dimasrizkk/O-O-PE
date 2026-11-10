package model.map;

import model.Position;

public class IndestructibleBlock extends Block {
    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override public boolean isDestructible() { return false; }
    @Override protected char activeSymbol() { return '#'; }
}
