package com.nangorblast.bomb;

import com.nangorblast.common.Position;
import com.nangorblast.player.Player;
import com.nangorblast.ui.SymbolTheme;
/**
 * PumpedBomb
 *
 * Bomb yang lebih kuat. Fuse 4,5 detik, jarak ledakan = blastRange Player + 2 (maksimum 7),
 * bisa menghancurkan Reinforced Block, damage ke Boss rentan = 2.
 */
public class PumpedBomb extends Bomb {
    /**
     * @param position  tile pemasangan
     * @param owner     Player pemilik
     * @param baseRange blastRange Player saat bomb dipasang (BELUM ditambah 2)
     */
    public PumpedBomb(Position position, Player owner, int baseRange) {
        // TODO: panggil super(position, owner, Math.min(baseRange + 2, 7), 4.5)
        //       Math.min dipakai agar range tidak pernah melewati batas 7
        super(position, owner, Math.min(baseRange+2, 7), 4.5);
    }

    @Override
    public BombType type() {
        // TODO: kembalikan BombType.PUMPED
        return BombType.PUMPED;
    }

    @Override
    public boolean breaksReinforced() {
        // TODO: kembalikan true
        return true;
    }

    @Override
    public int bossDamage() {
        // TODO: kembalikan 2
        return 2;
    }

    @Override
    public char getSymbol() {
        // TODO: kembalikan satu karakter untuk Pumped Bomb (beda dari Normal)
        return SymbolTheme.PUMPED_BOMB;
    }
}
