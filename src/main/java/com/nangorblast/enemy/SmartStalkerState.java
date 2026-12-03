package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class SmartStalkerState implements EnemyBehaviorState {
    private final int detectionRadius;

    public SmartStalkerState() {
        this(NormalEnemy.DETECTION_RANGE + 1);
    }

    public SmartStalkerState(int detectionRadius) {
        this.detectionRadius = detectionRadius;
    }

    @Override
    public void enter(NormalEnemy enemy, GameContext ctx) {
    }

    @Override
    public void update(NormalEnemy enemy, double dtSeconds, GameContext ctx) {
        List<Position> players = enemy.getPlayerPositions();
        Position target = enemy.findNearestPlayer(players);

        if (target == null || enemy.getPosition().manhattan(target) > detectionRadius) {
            enemy.changeState(new PatrolState(), ctx);
            return;
        }

        enemy.moveAccumulator += enemy.getSpeed() * dtSeconds;
        if (enemy.moveAccumulator < 1.0) {
            return;
        }
        enemy.moveAccumulator -= 1.0;

        Direction nextDir = computeBfsNextDirection(enemy.getPosition(), target, enemy.getMap());
        if (nextDir != null) {
            enemy.tryStep(nextDir, enemy.getMap());
        }
    }

    public Direction computeBfsNextDirection(Position start, Position goal, GameMap map) {
        if (map == null || start.equals(goal)) {
            return null;
        }

        Queue<Position> queue = new ArrayDeque<>();
        Map<Position, Direction> firstMove = new HashMap<>();

        for (Direction dir : Direction.values()) {
            Position neighbor = start.translate(dir);
            if (neighbor.equals(goal) || map.isWalkable(neighbor)) {
                queue.add(neighbor);
                firstMove.put(neighbor, dir);
            }
        }

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            if (current.equals(goal)) {
                return firstMove.get(current);
            }
            for (Direction dir : Direction.values()) {
                Position next = current.translate(dir);
                if (!firstMove.containsKey(next) && (next.equals(goal) || map.isWalkable(next))) {
                    firstMove.put(next, firstMove.get(current));
                    queue.add(next);
                }
            }
        }
        return null;
    }

    @Override
    public String getStateName() {
        return "SMART_BFS_CHASE";
    }
}