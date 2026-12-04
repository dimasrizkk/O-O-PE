package com.nangorblast.enemy;

import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class NormalEnemy extends Enemy {
    private static final Logger log = LoggerFactory.getLogger(NormalEnemy.class);
    public static final int DEFAULT_HEALTH = 1;
    public static final int DEFAULT_SCORE = 100;
    public static final int DETECTION_RANGE = 3;

    private static final List<String> MEDAN_TAUNTS = List.of(
            "PANIK GA? PANIKLAH MASA ENGGA!",
            "KAU PIKIR KAU JAGO KALI?!",
            "SINI KAU BAH, JANGAN LARI!",
            "LEDAKAN KAU MACAM PETASAN!",
            "UDA KU TANDAI MUKA KAU YA!",
            "MAU KEMANA KAU, DEK?!",
            "GAS TERUS BAH, GASPOL!",
            "SALAH JALAN KAU DI SINI!"
    );

    private final EnemyArchetype archetype;
    private final Position spawnPosition;
    private final DifficultyStrategy difficulty;
    private GameMap map;
    private List<Position> playerPositions = List.of();
    private EnemyBehaviorState behaviorState;
    private boolean scoreAwarded = false;

    private String currentTaunt = null;
    private double tauntTimer = 0.0;
    private double tauntCooldown = ThreadLocalRandom.current().nextDouble(2.0, 6.0);

    public NormalEnemy(Position spawnPosition, EnemyArchetype archetype, GameMap map) {
        this(spawnPosition, archetype, map, DifficultyStrategy.Level.NORMAL);
    }

    public NormalEnemy(Position spawnPosition, EnemyArchetype archetype, GameMap map, DifficultyStrategy difficulty) {
        super(spawnPosition, DEFAULT_HEALTH,
                archetype == EnemyArchetype.MAGMA_STALKER
                        ? difficulty.normalChaseSpeed()
                        : difficulty.normalPatrolSpeed(),
                DEFAULT_SCORE);
        this.spawnPosition = spawnPosition;
        this.archetype = archetype;
        this.difficulty = difficulty;
        this.map = map;
        this.behaviorState = new PatrolState();
    }

    @Override
    public void update(double dtSeconds, GameContext ctx) {
        if (!isAlive()) {
            currentTaunt = null;
            if (!scoreAwarded && ctx != null) {
                ctx.addScore(scoreValue);
                scoreAwarded = true;
            }
            return;
        }
        updateTaunt(dtSeconds, ctx);
        behaviorState.update(this, dtSeconds, ctx);
    }

    private void updateTaunt(double dtSeconds, GameContext ctx) {
        if (tauntTimer > 0.0) {
            tauntTimer -= dtSeconds;
            if (tauntTimer <= 0.0) {
                currentTaunt = null;
                tauntCooldown = ThreadLocalRandom.current().nextDouble(5.0, 10.0);
            }
            return;
        }
        tauntCooldown -= dtSeconds;
        if (tauntCooldown <= 0.0 && isPlayerWithinDetectionRange(playerPositions)) {
            // Batasi maksimal 2 bubble taunt bersamaan di layar agar tidak menumpuk
            long activeTaunts = (ctx == null || ctx.getEnemies() == null) ? 0 :
                    ctx.getEnemies().stream()
                            .filter(e -> e instanceof NormalEnemy ne && ne.getCurrentTaunt() != null)
                            .count();
            if (activeTaunts < 2) {
                triggerTaunt();
            } else {
                tauntCooldown = 2.0;
            }
        }
    }

    public void triggerTaunt() {
        this.currentTaunt = MEDAN_TAUNTS.get(ThreadLocalRandom.current().nextInt(MEDAN_TAUNTS.size()));
        this.tauntTimer = 2.8;
    }

    public String getCurrentTaunt() {
        return isAlive() ? currentTaunt : null;
    }

    public DifficultyStrategy getDifficulty() {
        return difficulty;
    }

    @Override
    public void takeDamage(int amount) {
        if (!isAlive() || amount <= 0) {
            return;
        }
        this.health -= amount;
        if (this.health <= 0) {
            this.health = 0;
            this.active = false;
            this.currentTaunt = null;
            log.info("NormalEnemy ({}) di {} dikalahkan!", archetype, position);
        }
    }

    public void changeState(EnemyBehaviorState nextState, GameContext ctx) {
        this.behaviorState = nextState;
        this.behaviorState.enter(this, ctx);
        if (!(nextState instanceof PatrolState) && currentTaunt == null && ThreadLocalRandom.current().nextBoolean()) {
            triggerTaunt();
        }
    }

    public boolean isPlayerWithinDetectionRange(List<Position> players) {
        int range = difficulty.detectionRadius();
        for (Position p : players) {
            if (this.position.manhattan(p) <= range) {
                return true;
            }
        }
        return false;
    }

    public Position findNearestPlayer(List<Position> players) {
        Position nearest = null;
        int bestDist = Integer.MAX_VALUE;
        for (Position p : players) {
            int dist = this.position.manhattan(p);
            if (dist < bestDist) {
                bestDist = dist;
                nearest = p;
            }
        }
        return nearest;
    }

    public void reset() {
        this.position = spawnPosition;
        this.health = DEFAULT_HEALTH;
        this.active = true;
        this.moveAccumulator = 0.0;
        this.scoreAwarded = false;
        this.currentTaunt = null;
        this.tauntTimer = 0.0;
        this.behaviorState = new PatrolState();
    }

    public EnemyArchetype getArchetype() { return archetype; }
    public GameMap getMap() { return map; }
    public void setMap(GameMap map) { this.map = map; }
    public List<Position> getPlayerPositions() { return playerPositions; }
    public void setPlayerPositions(List<Position> playerPositions) {
        this.playerPositions = playerPositions == null ? List.of() : List.copyOf(playerPositions);
    }
    public EnemyBehaviorState getBehaviorState() { return behaviorState; }

    @Override
    public char getSymbol() { return 'E'; }
}