package com.nangorblast.map;

import com.nangorblast.common.Position;

public class IndestructibleBlock extends Block {
    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override public boolean isDestructible() { return false; }
    @Override protected char activeSymbol() { return '#'; }
}
