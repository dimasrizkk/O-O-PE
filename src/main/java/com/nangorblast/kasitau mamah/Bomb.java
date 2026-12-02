// TODO: tambahkan package/import (Position, Tickable, Renderable, RenderLayer, GameContext) sesuai repo
package com.nangorblast.bomb;
import com.nangorblast.common.Damageable;
import com.nangorblast.common.Entity;
import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;
import com.nangorblast.player.Player;
// ini bakal disesuaiin sama penamaan dan nyimpen di reponya gmn

/**
 * Bomb (abstract)
 *
 * Induk dari NormalBomb, PumpedBomb, dan RemoteBomb. Berisi semua yang SAMA di ketiganya
 * (posisi, pemilik, jarak ledakan, hitung mundur, status aktif). Yang BEDA (jenis, bisa hancurkan
 * Reinforced, damage ke boss, simbol) dibuat abstract dan diisi tiap subclass (polymorphism).
 *
 * Bomb implement Tickable: game loop memanggil update() tiap tick sehingga fuse berkurang.
 * Pause otomatis menghentikan fuse karena waktu dihitung dari dtSeconds, bukan dari jam sistem.
 * JANGAN memakai Thread.sleep() di sini.
 */
public abstract class Bomb extends Entity implements Tickable, Renderable {
    protected int blastRange;
    protected double fuseTime;
    protected boolean active = true;
    protected boolean triggered = false;
    protected Player owner;

    /**
     * Konstruktor Bomb (protected: dipanggil subclass lewat super(...))
     *
     * @param position   tile tempat bomb dipasang
     * @param owner      Player yang memasang (dipakai untuk memanggil onBombFinished() saat meledak)
     * @param blastRange jarak ledakan YANG SUDAH FINAL (subclass boleh menghitung ulang, mis. Pumped +2)
     * @param fuseTime   hitung mundur dalam detik (Remote tidak memakainya)
     */
    protected Bomb(Position position, Player owner, int blastRange, double fuseTime) {
        // TODO: panggil super(position), lalu simpan owner, blastRange, fuseTime
        super(position);
        this.owner = owner;
        this.blastRange = blastRange;
        this.fuseTime = fuseTime;
    }

    /**
     * update (dari Tickable)
     *
     * Dipanggil game loop tiap tick. Mengurangi fuseTime sebesar dtSeconds.
     * Constraint: jika bomb sudah tidak aktif ATAU isManual() bernilai true (Remote), jangan lakukan apa-apa.
     *
     * @param dtSeconds detik yang berlalu sejak tick sebelumnya
     * @param ctx       dunia game (tidak dipakai di sini, tapi diwajibkan oleh Tickable)
     */
    @Override
    public void update(double dtSeconds, GameContext ctx) {
        // TODO: jika active dan bukan manual, kurangi fuseTime dengan dtSeconds
        if(active && !isManual()){ fuseTime -= dtSeconds;}
    }

    /**
     * readyToExplode
     *
     * Dipakai BombManager untuk menentukan bomb mana yang harus meledak sekarang.
     * Meledak jika masih aktif DAN salah satu terpenuhi:
     *  (1) triggered == true (terkena ledakan lain atau di-detonate pemain), atau
     *  (2) bukan manual dan fuseTime <= 0.
     *
     * @return true jika bomb harus meledak pada tick ini
     */
    public boolean readyToExplode() {
        // TODO: kembalikan kondisi di atas
        if(active && (triggered || (!isManual() && fuseTime<=0))) return true;
        return false;
    }

    /**
     * trigger
     *
     * Memaksa bomb meledak pada pemrosesan berikutnya. Dipanggil saat bomb ini terkena Explosion
     * bomb lain (chain reaction) atau saat pemain menekan tombol detonate (Remote).
     * Hanya menandai, TIDAK langsung meledak: BombManager yang memproses ledakannya.
     */
    public void trigger() {
        // TODO: set triggered = true
        this.triggered=true;
    }

    /**
     * deactivate
     *
     * Menandai bomb sudah meledak. Setelah ini isActive() false dan BombManager membuangnya dari daftar.
     * Penting: ledakan hanya boleh terjadi SEKALI per bomb (aturan satu aktivasi satu explosion).
     */
    public void deactivate() {
        // TODO: set active = false
        this.active=false;
    }

    /**
     * @return true jika bomb belum meledak
     */
    public boolean isActive() {
        // TODO: kembalikan active
        return active;
    }

    /**
     * @return jarak ledakan bomb ini (dipakai ExplosionCalculator)
     */
    public int getBlastRange() {
        // TODO: kembalikan blastRange
        return blastRange;
    }

    /**
     * @return Player pemilik bomb
     */
    public Player getOwner() {
        // TODO: kembalikan owner
        return owner;
    }

    /**
     * @return jenis bomb (NORMAL, PUMPED, atau REMOTE), diisi subclass
     */
    public abstract BombType type();

    /**
     * @return true jika ledakan bomb ini mampu menghancurkan Reinforced Block (hanya Pumped)
     */
    public abstract boolean breaksReinforced();

    /**
     * @return damage yang diberikan ke Boss yang sedang rentan (Normal 1, Pumped 2, Remote 1)
     */
    public abstract int bossDamage();

    /**
     * isManual
     *
     * @return true jika bomb tidak punya fuse dan hanya meledak lewat detonate (Remote). Default false.
     */
    public boolean isManual() {
        // TODO: kembalikan false (RemoteBomb akan override menjadi true)
        return false;
    }

    /**
     * getLayer (dari Renderable)
     *
     * @return RenderLayer.BOMB
     */
    @Override
    public RenderLayer getLayer() {
        // TODO: kembalikan RenderLayer.BOMB
        return RenderLayer.BOMB;
    }

    // getSymbol() (dari Renderable) TIDAK ditulis di sini: dibiarkan abstract, tiap subclass wajib mengisinya.
}
