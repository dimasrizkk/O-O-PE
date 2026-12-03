package com.nangorblast.enemy;

import com.nangorblast.common.Direction;
import com.nangorblast.common.Position;
import com.nangorblast.engine.GameContext;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.MapLoader;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EnemyAndHadesTest {

    @Test
    void factoryCreatesFiveNormalEnemiesAndOneHadesFromRedMountain() {
        GameMap map = new MapLoader().load(Path.of("config", "maps", "red_mountain.txt"));
        List<NormalEnemy> normals = EnemyFactory.createNormalEnemies(map);
        Hades hades = EnemyFactory.createBoss(map);

        assertEquals(5, normals.size());
        assertEquals(8, hades.getMaxHealth());
        assertEquals(8, hades.getHealth());
        assertEquals(1, hades.getCurrentPhase());
        assertFalse(hades.isVulnerable());
    }

    @Test
    void hadesVulnerabilityAndPhaseTransitionWorkAccordingToSpec() {
        GameMap map = new MapLoader().load(Path.of("config", "maps", "red_mountain.txt"));
        Hades hades = EnemyFactory.createBoss(map);
        GameContext ctx = new GameContext();

        hades.takeDamage(2);
        assertEquals(8, hades.getHealth());

        hades.changeState(new CooldownState(5.0, true), ctx);
        assertTrue(hades.isVulnerable());

        hades.takeDamage(2);
        hades.takeDamage(2);
        assertEquals(4, hades.getHealth());
        assertEquals(2, hades.getCurrentPhase());

        hades.update(4.1, ctx);
        assertFalse(hades.isVulnerable());
    }

    @Test
    void hadesFourAttackPatternsComputeValidTargets() {
        Position bossPos = new Position(9, 7);
        List<Position> players = List.of(new Position(5, 7));

        AttackPattern punch = new HeavyPunchAttack();
        assertEquals(3, punch.computeTargetTiles(bossPos, Direction.LEFT, players, 1, null).size());
        assertEquals(5, punch.computeTargetTiles(bossPos, Direction.LEFT, players, 2, null).size());

        AttackPattern spin = new SpinAttack();
        assertEquals(8, spin.computeTargetTiles(bossPos, Direction.LEFT, players, 1, null).size());
        assertEquals(24, spin.computeTargetTiles(bossPos, Direction.LEFT, players, 2, null).size());

        AttackPattern slam = new GroundSlamAttack();
        assertEquals(9, slam.computeTargetTiles(bossPos, Direction.LEFT, players, 1, null).size());
        assertEquals(12, slam.computeTargetTiles(bossPos, Direction.LEFT, players, 2, null).size());
    }
}