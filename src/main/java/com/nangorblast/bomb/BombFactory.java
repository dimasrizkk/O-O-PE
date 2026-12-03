package com.nangorblast.bomb;

import com.nangorblast.common.Position;
import com.nangorblast.player.Player;

public class BombFactory {
    public static Bomb createBomb(BombType type, Position pos, Player owner, int baseRange) {
        if (type == null) {
            throw new IllegalArgumentException("Tipe bomb tidak boleh null");
        }
        switch(type){
            case(NORMAL):
                return new NormalBomb(pos, owner, baseRange);
            case(PUMPED):
                return new PumpedBomb(pos, owner, baseRange);
            case(REMOTE):
                return new RemoteBomb(pos, owner, baseRange);
            default :
                throw new IllegalArgumentException("Tipe bomb tidak dikenal: "+type);
        }
    }
}
