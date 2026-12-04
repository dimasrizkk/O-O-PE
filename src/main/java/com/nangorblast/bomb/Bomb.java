package com.nangorblast.bomb;
import com.nangorblast.common.Direction;
import com.nangorblast.common.Entity;
import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.common.Tickable;
import com.nangorblast.engine.GameContext;
import com.nangorblast.player.Player;
import com.nangorblast.common.Renderable;


public abstract class Bomb extends Entity implements Tickable, Renderable {
    protected int blastRange;
    protected double fuseTime;
    protected boolean active = true;
    protected boolean triggered = false;
    protected Player owner;

    /** B02 Bomb Kick: kecepatan bomb meluncur setelah ditendang (tile per detik). */
    public static final double SLIDE_SPEED = 8.0;
    /** B02 Bomb Kick: jarak luncuran paling jauh (tile). */
    public static final int MAX_KICK_TILES = 3;
    /** Arah luncuran; null berarti bomb diam. */
    private Direction kickDirection;
    private double slideTimer;
    private int slideTilesLeft;


    protected Bomb(Position position, Player owner, int blastRange, double fuseTime) {
        super(position);
        this.owner = owner;
        this.blastRange = blastRange;
        this.fuseTime = fuseTime;
    }

    
    @Override
    public void update(double dtSeconds, GameContext ctx) {
        if(active && !isManual()){ fuseTime -= dtSeconds;}
        if (active && kickDirection != null) {
            slide(dtSeconds, ctx);
        }
    }

    /**
     * B02 Bomb Kick: mulai meluncur ke arah {@code dir}. Gagal (false) kalau tile
     * pertama di arah itu sudah terhalang.
     */
    public boolean kick(Direction dir, GameContext ctx) {
        if (!active || dir == null || BombManager.isBlockedForBomb(ctx, position.translate(dir))) {
            return false;
        }
        kickDirection = dir;
        slideTimer = 0;
        slideTilesLeft = MAX_KICK_TILES;
        return true;
    }

    public boolean isSliding() {
        return kickDirection != null;
    }

    /**
     * Maju 1 tile tiap 1/SLIDE_SPEED detik, paling jauh MAX_KICK_TILES tile, berhenti
     * lebih awal kalau tile berikutnya terhalang. Fuse tetap berjalan.
     */
    private void slide(double dtSeconds, GameContext ctx) {
        slideTimer += dtSeconds;
        double secondsPerTile = 1.0 / SLIDE_SPEED;
        while (kickDirection != null && slideTimer >= secondsPerTile) {
            slideTimer -= secondsPerTile;
            Position next = position.translate(kickDirection);
            if (BombManager.isBlockedForBomb(ctx, next)) {
                kickDirection = null;
                slideTimer = 0;
            } else {
                position = next;
                slideTilesLeft--;
                if (slideTilesLeft <= 0) {
                    kickDirection = null;
                    slideTimer = 0;
                }
            }
        }
    }

    
    public boolean readyToExplode() {
        if(active && (triggered || (!isManual() && fuseTime<=0))) return true;
        return false;
    }

    
    public void trigger() {
        this.triggered=true;
    }

    
    public void deactivate() {
        this.active=false;
    }

    
    public boolean isActive() {
        return active;
    }

    
    public int getBlastRange() {
        return blastRange;
    }

    
    public Player getOwner() {
        return owner;
    }

    public abstract BombType type();

    public abstract boolean breaksReinforced();

    public abstract int bossDamage();

    public boolean isManual() {
        return false;
    }

    @Override
    public RenderLayer getLayer() {
        return RenderLayer.BOMB;
    }
}
