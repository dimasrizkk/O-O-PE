package com.nangorblast.bomb;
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

    
    protected Bomb(Position position, Player owner, int blastRange, double fuseTime) {
        super(position);
        this.owner = owner;
        this.blastRange = blastRange;
        this.fuseTime = fuseTime;
    }

    
    @Override
    public void update(double dtSeconds, GameContext ctx) {
        if(active && !isManual()){ fuseTime -= dtSeconds;}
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
