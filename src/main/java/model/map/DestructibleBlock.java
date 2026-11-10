package model.map;

import model.Position;

public class DestructibleBlock extends Block {
    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override public boolean isDestructible() { return true; }
    @Override protected char activeSymbol() { return 'D'; }
}
