package com.nangorblast.bomb;

import com.nangorblast.common.Position;
import com.nangorblast.player.Player;
import com.nangorblast.ui.SymbolTheme;

public class NormalBomb extends Bomb {
    public NormalBomb(Position position, Player owner, int baseRange) {
        super(position, owner, baseRange, 3.0);
    }

    @Override
    public BombType type() {
        return BombType.NORMAL;
    }

    @Override
    public boolean breaksReinforced() {
        return false;
    }

    @Override
    public int bossDamage() {
        return 1;
    }

    @Override
    public char getSymbol() {
        return SymbolTheme.NORMAL_BOMB;
    }
}
