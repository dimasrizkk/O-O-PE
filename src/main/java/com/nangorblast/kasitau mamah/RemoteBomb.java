package com.nangorblast.bomb;

import com.nangorblast.common.Position;
import com.nangorblast.player.Player;
import com.nangorblast.ui.SymbolTheme;
/**
 * RemoteBomb
 *
 * Bomb tanpa fuse. Hanya meledak saat pemain menekan tombol detonate (Player.detonate()).
 * Hanya bisa dipilih/dipasang setelah Player mengambil Remote Detonator.
 * Jarak ledakan = blastRange Player, tidak bisa hancurkan Reinforced, damage ke Boss rentan = 1.
 */
public class RemoteBomb extends Bomb {
    /**
     * @param position  tile pemasangan
     * @param owner     Player pemilik
     * @param baseRange blastRange Player saat bomb dipasang
     */
    public RemoteBomb(Position position, Player owner, int baseRange) {
        // TODO: panggil super(position, owner, baseRange, 0). Nilai fuse tidak dipakai karena isManual() true
        super(position, owner, baseRange, 0);
    }

    @Override
    public BombType type() {
        // TODO: kembalikan BombType.REMOTE
        return BombType.REMOTE;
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
    public boolean isManual() {
        // TODO: kembalikan true supaya update() tidak mengurangi fuse dan readyToExplode() tidak memakai fuse
        return true;
    }

    @Override
    public char getSymbol() {
        // TODO: kembalikan satu karakter untuk Remote Bomb (beda dari dua bomb lain)
        return SymbolTheme.REMOTE_BOMB;
    }
}
