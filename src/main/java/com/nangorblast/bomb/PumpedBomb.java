package com.nangorblast.bomb;

import com.nangorblast.common.Position;
import com.nangorblast.player.Player;
import com.nangorblast.ui.SymbolTheme;

public class PumpedBomb extends Bomb {
    public PumpedBomb(Position position, Player owner, int baseRange) {
        super(position, owner, Math.min(baseRange+2, 7), 4.5);
    }

    @Override
    public BombType type() {
        return BombType.PUMPED;
    }

    @Override
    public boolean breaksReinforced() {
        return true;
    }

    @Override
    public int bossDamage() {
        return 2;
    }

    @Override
    public char getSymbol() {
        return SymbolTheme.PUMPED_BOMB;
    }
}
