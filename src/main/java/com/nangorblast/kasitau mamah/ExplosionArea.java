package com.nangorblast.explosion;

import com.nangorblast.common.Position;
// TODO: tambahkan package/import (Position) sesuai repo
import java.util.List;
import java.util.Set;

/**
 * ExplosionArea (record)
 *
 * Hasil perhitungan satu ledakan: DAFTAR TILE yang terkena api dan DAFTAR POSISI block yang akan pecah.
 * Record = class ringkas untuk data yang tidak berubah; Java otomatis membuat konstruktor dan getter
 * (tiles() dan blocksToDestroy()). Tile milik block yang pecah TIDAK ikut dalam tiles.
 */
public record ExplosionArea(Set<Position> tiles, List<Position> blocksToDestroy) {
    /**
     * contains
     *
     * @param p posisi yang dicek
     * @return true jika p berada di dalam area api
     */
    public boolean contains(Position p) {
        // TODO: kembalikan apakah tiles memuat p
        return tiles.contains(position);
    }
}