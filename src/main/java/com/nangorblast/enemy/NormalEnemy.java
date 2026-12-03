package com.nangorblast.enemy;

import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class NormalEnemy extends Enemy {
    private static final Logger log = LoggerFactory.getLogger(NormalEnemy.class);
    public static final int DEFAULT_HEALTH = 1;
    public static final int DEFAULT_SCORE = 100;
    public static final int DETECTION_RANGE = 3;

    private final EnemyArchetype archetype;
    private final Position spawnPosition;
    private GameMap map;
    private List<Position> playerPositions = List.of();
    private EnemyBehaviorState behaviorState;
    private boolean scoreAwarded = false;

    public NormalEnemy(Position spawnPosition, EnemyArchetype archetype, GameMap map) {
        super(spawnPosition, DEFAULT_HEALTH, archetype == EnemyArchetype.MAGMA_STALKER ? 2.2 : 1.8, DEFAULT_SCORE);
        this.spawnPosition = spawnPosition;
        this.archetype = archetype;
        this.map = map;
        this.behaviorState = new PatrolState();
    }

    @Override
    public void update(double dtSeconds, GameContext ctx) {
        if (!isAlive()) {
            if (!scoreAwarded && ctx != null) {
                ctx.addScore(scoreValue);
                scoreAwarded = true;
            }
            return;
        }
        behaviorState.update(this, dtSeconds, ctx);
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
            log.info("NormalEnemy ({}) di {} dikalahkan!", archetype, position);
        }
    }

    public void changeState(EnemyBehaviorState nextState, GameContext ctx) {
        this.behaviorState = nextState;
        this.behaviorState.enter(this, ctx);
    }

    public boolean isPlayerWithinDetectionRange(List<Position> players) {
        for (Position p : players) {
            if (this.position.manhattan(p) <= DETECTION_RANGE) {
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
        this.behaviorState = new PatrolState();
    }

    public EnemyArchetype getArchetype() {
        return archetype;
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

    public EnemyBehaviorState getBehaviorState() {
        return behaviorState;
    }

    @Override
    public char getSymbol() {
        return 'E';
    }
}