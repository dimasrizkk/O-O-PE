package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.common.RenderLayer;
import com.nangorblast.engine.GameContext;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.map.GameMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public abstract class Boss extends Enemy {
    private static final Logger log = LoggerFactory.getLogger(Boss.class);

    protected final int maxHealth;
    protected final Position spawnPosition;
    protected int currentPhase;
    protected Direction direction;
    protected AttackPattern attackPattern;
    protected AttackPattern lastAttackPattern;
    protected double attackCooldown;
    protected boolean vulnerable;
    protected double vulnerableTimer;

    protected GameMap map;
    protected List<Position> playerPositions = List.of();
    protected List<Position> lockedTargetTiles = List.of();
    protected BossLifecycleState lifecycleState;
    private boolean scoreAwarded = false;
    private double visualTimer = 0.0;
    private final List<BossEventListener> listeners = new ArrayList<>();

    protected Boss(Position spawnPosition, int maxHealth, double speed, int scoreValue, GameMap map) {
        super(spawnPosition, maxHealth, speed, scoreValue);
        this.spawnPosition = spawnPosition;
        this.maxHealth = maxHealth;
        this.currentPhase = 1;
        this.direction = Direction.LEFT;
        this.attackCooldown = 0.0;
        this.vulnerable = false;
        this.vulnerableTimer = 0.0;
        this.map = map;
        this.lifecycleState = new CooldownState(2.0, false);
    }

    protected abstract List<AttackPattern> getAvailablePatterns();

    protected abstract boolean triggersVulnerability(AttackPattern pattern);

    @Override
    public void update(double dtSeconds, GameContext ctx) {
        this.visualTimer += dtSeconds;
        if (!isAlive()) {
            if (!scoreAwarded && ctx != null) {
                ctx.addScore(scoreValue);
                scoreAwarded = true;
            }
            return;
        }

        if (vulnerable) {
            vulnerableTimer -= dtSeconds;
            if (vulnerableTimer <= 0.0) {
                vulnerable = false;
                for (BossEventListener l : listeners) {
                    l.onVulnerabilityChanged(this, false);
                }
                vulnerableTimer = 0.0;
                log.info("Boss {} tidak lagi rentan (vulnerable berakhir)", getClass().getSimpleName());
            }
        }

        lifecycleState.update(this, dtSeconds, ctx);
    }

    @Override
    public void takeDamage(int amount) {
        if (!isAlive() || !vulnerable || amount <= 0) {
            return;
        }
        this.health -= amount;
        log.info("Boss {} menerima {} damage! Sisa HP: {}/{}", getClass().getSimpleName(), amount, Math.max(0, health), maxHealth);

        if (this.health <= maxHealth / 2 && this.currentPhase == 1) {
            this.currentPhase = 2;
            for (BossEventListener l : listeners) {
                l.onPhaseChanged(this, currentPhase);
            }
            log.info("Boss {} memasuki FASE 2!", getClass().getSimpleName());
        }

        if (this.health <= 0) {
            this.health = 0;
            this.active = false;
            this.vulnerable = false;
            this.lockedTargetTiles = List.of();
            for (BossEventListener l : listeners) {
                l.onBossDefeated(this);
            }
            log.info("Boss {} dikalahkan!", getClass().getSimpleName());
        }
    }

    public AttackPattern selectNextAttackPattern(GameContext ctx) {
        List<AttackPattern> allPatterns = getAvailablePatterns();
        List<AttackPattern> executable = new ArrayList<>();
        for (AttackPattern p : allPatterns) {
            if (p.canExecute(position, playerPositions, ctx)) {
                executable.add(p);
            }
        }
        if (executable.isEmpty()) {
            executable.addAll(allPatterns);
        }

        if (executable.size() > 1 && lastAttackPattern != null) {
            List<AttackPattern> withoutLast = new ArrayList<>();
            for (AttackPattern p : executable) {
                if (p != lastAttackPattern) {
                    withoutLast.add(p);
                }
            }
            if (!withoutLast.isEmpty()) {
                executable = withoutLast;
            }
        }

        AttackPattern chosen = executable.get(ThreadLocalRandom.current().nextInt(executable.size()));
        this.attackPattern = chosen;
        this.lastAttackPattern = chosen;
        return chosen;
    }

    public void lockTargetsForCurrentPattern() {
        lockTargetsForCurrentPattern(null);
    }

    public void lockTargetsForCurrentPattern(GameContext ctx) {
        if (attackPattern == null) {
            this.lockedTargetTiles = List.of();
            return;
        }
        List<Position> tiles = attackPattern.computeTargetTiles(
                this.position, this.direction, this.playerPositions, this.currentPhase, ctx
        );
        this.lockedTargetTiles = tiles == null ? List.of() : List.copyOf(tiles);
    }

    public void updateFacingDirectionTowardNearestPlayer() {
        Position target = findNearestPlayer();
        if (target == null) {
            return;
        }
        int dx = target.x() - position.x();
        int dy = target.y() - position.y();
        if (Math.abs(dx) >= Math.abs(dy)) {
            this.direction = dx >= 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            this.direction = dy >= 0 ? Direction.DOWN : Direction.UP;
        }
    }

    public Position findNearestPlayer() {
        Position nearest = null;
        int bestDist = Integer.MAX_VALUE;
        for (Position p : playerPositions) {
            int dist = this.position.manhattan(p);
            if (dist < bestDist) {
                bestDist = dist;
                nearest = p;
            }
        }
        return nearest;
    }

    public void changeState(BossLifecycleState nextState, GameContext ctx) {
        this.lifecycleState = nextState;
        this.lifecycleState.enter(this, ctx);
    }

    public void activateVulnerability(double durationSeconds) {
        this.vulnerable = true;
        this.vulnerableTimer = durationSeconds;
        for (BossEventListener l : listeners) {
            l.onVulnerabilityChanged(this, true);
        }
        log.info("Boss {} menjadi RENTAN selama {} detik!", getClass().getSimpleName(), durationSeconds);
    }

    public void clearVulnerability() {
        if (this.vulnerable) {
            this.vulnerable = false;
            this.vulnerableTimer = 0.0;
            for (BossEventListener l : listeners) {
                l.onVulnerabilityChanged(this, false);
            }
        } else {
            this.vulnerable = false;
            this.vulnerableTimer = 0.0;
        }
    }

    public List<GameSnapshot.RenderItem> getWarningRenderItems() {
        if (!isAlive() || !"WARNING".equals(lifecycleState.getStateName()) || lockedTargetTiles.isEmpty()) {
            return List.of();
        }
        List<GameSnapshot.RenderItem> items = new ArrayList<>(lockedTargetTiles.size());
        for (Position tile : lockedTargetTiles) {
            items.add(new GameSnapshot.RenderItem(tile, '!', RenderLayer.WARNING));
        }
        return items;
    }

    public List<GameSnapshot.RenderItem> getAttackRenderItems() {
        if (!isAlive() || !"ATTACKING".equals(lifecycleState.getStateName()) || lockedTargetTiles.isEmpty()) {
            return List.of();
        }
        List<GameSnapshot.RenderItem> items = new ArrayList<>(lockedTargetTiles.size());
        for (Position tile : lockedTargetTiles) {
            items.add(new GameSnapshot.RenderItem(tile, '*', RenderLayer.BOSS_ATTACK));
        }
        return items;
    }

    public boolean isTileInActiveAttack(Position pos) {
        return isAlive()
                && "ATTACKING".equals(lifecycleState.getStateName())
                && lockedTargetTiles.contains(pos);
    }

    public void reset() {
        this.position = spawnPosition;
        this.health = maxHealth;
        this.currentPhase = 1;
        this.direction = Direction.LEFT;
        this.attackPattern = null;
        this.lastAttackPattern = null;
        this.attackCooldown = 0.0;
        this.vulnerable = false;
        this.vulnerableTimer = 0.0;
        this.visualTimer = 0.0;
        this.active = true;
        this.scoreAwarded = false;
        this.lockedTargetTiles = List.of();
        this.lifecycleState = new CooldownState(2.0, false);
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public AttackPattern getAttackPattern() {
        return attackPattern;
    }

    public double getAttackCooldown() {
        return attackCooldown;
    }

    public void setAttackCooldown(double attackCooldown) {
        this.attackCooldown = attackCooldown;
    }

    public boolean isVulnerable() {
        return vulnerable;
    }

    public List<Position> getLockedTargetTiles() {
        return lockedTargetTiles;
    }

    public void setLockedTargetTiles(List<Position> lockedTargetTiles) {
        this.lockedTargetTiles = lockedTargetTiles == null ? List.of() : List.copyOf(lockedTargetTiles);
    }

    public GameMap getMap() {
        return map;
    }

    public void setMap(GameMap map) {
        this.map = map;
    }

    public List<Position> getPlayerPositions() {
        return playerPositions;
    }

    public void setPlayerPositions(List<Position> playerPositions) {
        this.playerPositions = playerPositions == null ? List.of() : List.copyOf(playerPositions);
    }

    public BossLifecycleState getLifecycleState() {
        return lifecycleState;
    }

    public void addBossEventListener(BossEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void teleportTo(Position newPos) {
        if (newPos != null && map != null && map.isWalkable(newPos)) {
            this.position = newPos;
        }
    }

    @Override
    public char getSymbol() {
        if (!isAlive()) {
            return 'x';
        }
        boolean blink = ((int) (visualTimer / 0.25)) % 2 == 0;
        char base = getBaseSymbol();

        if (vulnerable) {
            return blink ? 'v' : 'V';
        }
        String state = lifecycleState != null ? lifecycleState.getStateName() : "COOLDOWN";
        if ("WARNING".equals(state) || "ATTACKING".equals(state)) {
            return blink ? '*' : base;
        }
        if (currentPhase >= 2) {
            return blink ? '@' : base;
        }
        return base;
    }

    protected char getBaseSymbol() {
        return 'B';
    }
}