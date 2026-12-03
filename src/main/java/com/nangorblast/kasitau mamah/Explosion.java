package com.nangorblast.explosion;

import com.nangorblast.common.Damageable;
import com.nangorblast.common.Position;
import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;

// TODO: tambahkan package/import (Position, Tickable, GameContext) sesuai repo
import java.util.HashSet;
import java.util.Set;

/**
 * Explosion
 *
 * Satu ledakan yang menyala selama 0,5 detik di area tertentu. Dibuat BombManager saat sebuah bomb meledak.
 * Explosion implement Tickable agar waktu menyalanya berkurang tiap tick (dan ikut berhenti saat pause).
 * Aturan penting: SATU Explosion hanya boleh melukai SATU target sekali (alreadyHit), supaya target yang
 * berdiri di api selama 0,5 detik tidak dilukai berkali-kali. Player TIDAK kebal terhadap ledakan bombnya sendiri.
 */
public class Explosion implements Tickable {
    private double duration = 0.5;
    private double timeLeft = 0.5;
    private ExplosionArea area;
    private int damage;
    private Set<Damageable> alreadyHit = new HashSet<Damageable>();

    /**
     * Konstruktor Explosion
     *
     * @param area   area api hasil ExplosionCalculator
     * @param damage damage yang diberikan ke target (diambil dari bomb.bossDamage(); CEK SPEK F05 untuk damage ke Normal Enemy)
     */
    public Explosion(ExplosionArea area, int damage) {
        // TODO: simpan area dan damage, lalu timeLeft = duration
        this.area = area;
        this.damage = damage;
        this.timeLeft = duration;
    }

    /**
     * update (dari Tickable)
     *
     * @param dtSeconds detik yang berlalu sejak tick sebelumnya
     * @param ctx       dunia game (tidak dipakai di sini)
     */
    @Override
    public void update(double dtSeconds, GameContext ctx) {
        // TODO: kurangi timeLeft dengan dtSeconds
        timeLeft -= dtSeconds;
    }

    /**
     * @return true selama timeLeft > 0 (ledakan masih menyala)
     */
    public boolean isActive() {
        // TODO: kembalikan timeLeft > 0
        return timeLeft > 0;
    }

    /**
     * tryHit
     *
     * Melukai target jika berada di area api. Dipanggil BombManager tiap tick untuk Player, Enemy, dan Boss.
     * Constraint: tiap target hanya boleh kena sekali selama Explosion ini menyala.
     *
     * @param target    yang akan dilukai (Player, Enemy, atau Boss)
     * @param targetPos posisi target saat ini
     */
    public void tryHit(Damageable target, Position targetPos) {
        // TODO:
        // 1. Jika !isActive() atau !area.contains(targetPos): return
        // 2. Jika alreadyHit.add(target) bernilai false (sudah pernah kena): return
        //    (Set.add mengembalikan false jika elemen sudah ada, jadi satu baris ini sekaligus mencatat dan mengecek)
        // 3. target.takeDamage(damage)
        if(target == null || !isActive() || !area.contains(targetPos)){ return;}
        if(!alreadyHit.add(target)){return;}
        target.takeDamage(damage);
    }

    /**
     * @return area api (dipakai renderer untuk menggambar tiap tile ledakan)
     */
    public ExplosionArea getArea() {
        // TODO: kembalikan area
        return area;
    }
}