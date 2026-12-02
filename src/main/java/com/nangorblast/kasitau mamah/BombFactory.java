package com.nangorblast.bomb;

import com.nangorblast.common.Position;
import com.nangorblast.player.Player;
/**
 * BombFactory (pola Factory)
 *
 * Tujuan: Player cukup bilang "buatkan bomb jenis X" tanpa tahu class mana yang dibuat.
 * Kalau nanti ada jenis bomb baru, cukup tambah satu cabang di sini, Player tidak perlu diubah.
 * Class ini hanya berisi method static, tidak perlu dibuat objeknya.
 */
public class BombFactory {
    /**
     * createBomb
     *
     * @param type      jenis bomb yang diminta
     * @param pos       tile pemasangan
     * @param owner     Player pemilik
     * @param baseRange blastRange Player saat ini
     * @return objek bomb sesuai jenis (NormalBomb, PumpedBomb, atau RemoteBomb)
     */
    public static Bomb createBomb(BombType type, Position pos, Player owner, int baseRange) {
        // TODO: pakai switch pada type; tiap case mengembalikan "new NormalBomb(pos, owner, baseRange)" dst.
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
