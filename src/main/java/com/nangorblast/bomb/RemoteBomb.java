package com.nangorblast.bomb;

import com.nangorblast.common.Position;
import com.nangorblast.player.Player;
import com.nangorblast.ui.SymbolTheme;

public class RemoteBomb extends Bomb {

    public RemoteBomb(Position position, Player owner, int baseRange) {
        super(position, owner, baseRange, 0);
    }

    @Override
    public BombType type() {
        return BombType.REMOTE;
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
    public boolean isManual() {
        return true;
    }

    @Override
    public char getSymbol() {
        return SymbolTheme.REMOTE_BOMB;
    }
}
