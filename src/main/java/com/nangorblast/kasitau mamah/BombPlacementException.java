// TODO: tambahkan package/import (GameException ada di paket engine, salin sebagai «common» di diagram)
package com.nangorblast.exception;

/**
 * BombPlacementException
 *
 * Dilempar Player.placeBomb() saat bomb gagal dipasang:
 *  - kapasitas bomb sudah penuh (activeBombs >= bombCapacity), atau
 *  - sudah ada bomb di tile tempat player berdiri.
 * Extends GameException (unchecked), jadi compiler tidak memaksa try/catch. Karena itu
 * pemanggil di input handler (milik Dimas) WAJIB menangkapnya dan menampilkan pesannya
 * lewat renderer.setStatusMessage(...), supaya game tidak crash saat player menekan tombol bomb.
 */
public class BombPlacementException extends GameException {
    /**
     * @param message pesan kegagalan yang akan ditampilkan ke pemain
     */
    public BombPlacementException(String message) {
        // TODO: teruskan message ke super (cek konstruktor GameException milik Dimas)
        super(message);
    }
}
