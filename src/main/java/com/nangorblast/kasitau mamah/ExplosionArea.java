package com.nangorblast.explosion;

import com.nangorblast.common.Position;
import java.util.List;
import java.util.Set;
/**
 * Hasil perhitungan area sebuah ledakan: tile yang terkena api dan
 * block yang harus dihancurkan. Immutable.
 *
 * @param tiles           tile yang terkena ledakan (termasuk pusat); TIDAK
 *                        memuat tile block penghenti
 * @param blocksToDestroy posisi block yang hancur akibat ledakan ini
 */
public record ExplosionArea(Set<Position> tiles, List<Position> blocksToDestroy) {
    public ExplosionArea {
        // TODO: ganti kedua parameter dengan salinan immutable
        //       (Set.copyOf / List.copyOf) supaya aman dibaca lintas thread.
        tiles = Set.copyOf(tiles);
        blocksToDestroy = List.copyOf(blocksToDestroy);
        
    }

    public boolean contains(Position p) {
        // TODO: kembalikan apakah p ada di tiles.
        // Dipakai Explosion (cek korban) dan BombManager (cek bomb berantai).
        return tiles.contains(p);
    }
}