package com.nangorblast.map;

import com.nangorblast.common.Position;

public class DestructibleBlock extends Block {
    // true kalau remote detonator ketutup di block ini (posisinya fix, ga ikut drop 30%)
    private boolean hidesRemoteDetonator = false;

    public DestructibleBlock(Position position) {
        super(position);
    }

    public boolean hidesRemoteDetonator() {
        return hidesRemoteDetonator;
    }

    void setHidesRemoteDetonator(boolean value) {
        this.hidesRemoteDetonator = value;
    }

    @Override public boolean isDestructible() { return true; }
    @Override protected char activeSymbol() { return 'D'; }
}
