package com.nangorblast.enemy;

import com.nangorblast.common.Position;
import com.nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.List;

public final class EnemyFactory {
    private EnemyFactory() {}

    public static List<NormalEnemy> createNormalEnemies(GameMap map) {
        return createNormalEnemies(map, DifficultyStrategy.Level.NORMAL);
    }

    public static List<NormalEnemy> createNormalEnemies(GameMap map, DifficultyStrategy difficulty) {
        List<Position> spawns = map.getEnemySpawns();
        List<NormalEnemy> enemies = new ArrayList<>(spawns.size());
        for (int i = 0; i < spawns.size(); i++) {
            EnemyArchetype archetype = (i % 2 == 0)
                    ? EnemyArchetype.MAGMA_GUARD
                    : EnemyArchetype.MAGMA_STALKER;
            enemies.add(new NormalEnemy(spawns.get(i), archetype, map, difficulty));
        }
        return enemies;
    }

    public static Hades createBoss(GameMap map) {
        return new Hades(map.getBossSpawn(), map);
    }

    public static DimasGanteng createDimasGantengBoss(GameMap map) {
        return createDimasGantengBoss(map, DifficultyStrategy.Level.NORMAL);
    }

    public static DimasGanteng createDimasGantengBoss(GameMap map, DifficultyStrategy difficulty) {
        return new DimasGanteng(map.getBossSpawn(), map, difficulty);
    }

    public static BossPhaseManager createSequentialBossManager(GameMap map) {
        return createSequentialBossManager(map, DifficultyStrategy.Level.NORMAL);
    }

    public static BossPhaseManager createSequentialBossManager(GameMap map, DifficultyStrategy difficulty) {
        return new BossPhaseManager(createBoss(map), map, difficulty);
    }

    public static List<Enemy> createAllEnemies(GameMap map) {
        List<Enemy> all = new ArrayList<>();
        all.addAll(createNormalEnemies(map));
        all.add(createBoss(map));
        return all;
    }
}