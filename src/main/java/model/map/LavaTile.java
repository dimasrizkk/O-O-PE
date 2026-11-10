package model.map;

import model.Position;
import model.map.lava.DormantPhase;
import model.map.lava.EruptingPhase;
import model.map.lava.LavaPhase;

public class LavaTile extends Tile {
    private volatile LavaPhase phase = DormantPhase.INSTANCE;
    private volatile int eruptionCount = 0;
    private double elapsed = 0;

    public LavaTile(Position position) {
        super(position);
    }

    /** Dipanggil game loop tiap frame. Kalau game di-pause, cukup jangan panggil method ini. */
    public synchronized void update(double deltaSeconds) {
        elapsed += deltaSeconds;
        while (elapsed >= phase.duration()) {
            elapsed -= phase.duration();
            phase = phase.next();
            if (phase == EruptingPhase.INSTANCE) {
                eruptionCount++;
            }
        }
    }

    /** Dipanggil saat restart: kembali ke kondisi awal. */
    public synchronized void reset() {
        phase = DormantPhase.INSTANCE;
        elapsed = 0;
        eruptionCount = 0;
    }

    public LavaState getState() { return phase.type(); }
    public boolean isDangerous() { return phase.isDangerous(); }

    /** Nomor erupsi saat ini. Dipakai untuk memastikan Player kena maksimal 1 damage per erupsi. */
    public int getEruptionCount() { return eruptionCount; }

    @Override public boolean isWalkable() { return true; }
    @Override public boolean blocksExplosion() { return false; }
    @Override public char getSymbol() { return phase.symbol(); }
}
