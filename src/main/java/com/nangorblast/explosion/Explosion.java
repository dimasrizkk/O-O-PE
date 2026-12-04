package com.nangorblast.explosion;

import com.nangorblast.common.Damageable;
import com.nangorblast.common.Position;
import com.nangorblast.common.Tickable;
import com.nangorblast.enemy.Boss;
import com.nangorblast.engine.GameContext;

import java.util.HashSet;
import java.util.Set;

public class Explosion implements Tickable {
    private double duration = 0.5;
    private double timeLeft = 0.5;
    private ExplosionArea area;
    private int damage;
    private Set<Damageable> alreadyHit = new HashSet<Damageable>();

    public Explosion(ExplosionArea area, int damage) {
        this.area = area;
        this.damage = damage;
        this.timeLeft = duration;
    }

    @Override
    public void update(double dtSeconds, GameContext ctx) {
        timeLeft -= dtSeconds;
    }

    public boolean isActive() {
        return timeLeft > 0;
    }

    public void tryHit(Damageable target, Position targetPos) {
        if (target == null || !isActive() || !area.contains(targetPos)) {
            return;
        }
        // Jangan habiskan jatah hit ledakan saat Boss masih kebal (belum vulnerable)
        if (target instanceof Boss boss && !boss.isVulnerable()) {
            return;
        }
        if (!alreadyHit.add(target)) {
            return;
        }
        target.takeDamage(damage);
    }

    public ExplosionArea getArea() {
        return area;
    }
}