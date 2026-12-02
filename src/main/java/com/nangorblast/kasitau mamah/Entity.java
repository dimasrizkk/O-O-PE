// TODO: tambahkan 'package ...;' dan import (Position) sesuai struktur repo kelompok

/**
 * Entity (abstract)
 *
 * Induk dari semua benda di game yang punya posisi di peta: Player, Bomb, PowerUp.
 * Tujuannya supaya atribut position dan getPosition() cukup ditulis satu kali di sini,
 * bukan diulang di tiga class. Karena abstract, Entity tidak boleh dibuat langsung (new Entity(...)).
 */
public abstract class Entity {
    protected Position position;

    /**
     * Konstruktor Entity (protected: hanya boleh dipanggil oleh subclass lewat super(...))
     *
     * @param position posisi awal entity di peta
     */
    protected Entity(Position position) {
        // TODO: simpan parameter position ke field position
        this.position = position;
    }

    /**
     * getPosition
     *
     * @return posisi entity saat ini
     */
    public Position getPosition() {
        // TODO: kembalikan field position
        return position;
    }
}
