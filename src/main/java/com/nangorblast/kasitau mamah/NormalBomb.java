package com.nangorblast.bomb;

import com.nangorblast.common.Position;
import com.nangorblast.player.Player;
import com.nangorblast.ui.SymbolTheme;
/**
 * NormalBomb
 *
 * Bomb standar. Fuse 3 detik, jarak ledakan = blastRange milik Player, tidak bisa
 * menghancurkan Reinforced Block, damage ke Boss rentan = 1.
 */
public class NormalBomb extends Bomb {
    /**
     * @param position  tile pemasangan
     * @param owner     Player pemilik
     * @param baseRange blastRange Player saat bomb dipasang
     */
    public NormalBomb(Position position, Player owner, int baseRange) {
        // TODO: panggil super(position, owner, baseRange, 3.0)
        super(position, owner, baseRange, 3.0);
    }

    @Override
    public BombType type() {
        // TODO: kembalikan BombType.NORMAL
        return BombType.NORMAL;
    }

    @Override
    public boolean breaksReinforced() {
        // TODO: kembalikan false
        return false;
    }

    @Override
    public int bossDamage() {
        // TODO: kembalikan 1
        return 1;
    }

    @Override
    public char getSymbol() {
        // TODO: kembalikan satu karakter untuk Normal Bomb (cocokkan dengan SymbolTheme milik Dimas)
        return SymbolTheme.NORMAL_BOMB;
    }
}
