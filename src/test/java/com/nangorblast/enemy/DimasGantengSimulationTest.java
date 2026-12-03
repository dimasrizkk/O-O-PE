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

class DimasGantengSimulationTest {

    @Test
    void runFullEnemyAndSequentialBossSimulation() {
        GameMap map = new MapLoader().load(Path.of("config/maps/red_mountain.txt"));
        GameContext ctx = new GameContext();
        Position playerPos = map.getPlayerSpawn();
        List<Position> players = List.of(playerPos);

        System.out.println("============================================================");
        System.out.println(" SIMULASI NANGOR BLAST: NORMAL ENEMY -> HADES -> DIMASGANTENG");
        System.out.println("============================================================");

        // 1. Simulasi Normal Enemy (Smart BFS Chase)
        List<NormalEnemy> enemies = EnemyFactory.createNormalEnemies(map);
        NormalEnemy stalker = enemies.get(0);
        Position targetNearStalker = stalker.getPosition().translate(Direction.RIGHT, 1);
        stalker.changeState(new SmartStalkerState(6), ctx);
        stalker.setPlayerPositions(List.of(targetNearStalker));

        System.out.println("\n[1] NORMAL ENEMY AI (BFS):");
        System.out.println(" - Posisi awal  : " + stalker.getPosition() + " | State: " + stalker.getBehaviorState().getStateName());
        stalker.update(1.0, ctx);
        System.out.println(" - Setelah kejar: " + stalker.getPosition() + " | Simbol: '" + stalker.getSymbol() + "'");

        // 2. Simulasi Kemunculan Beruntun: Hades -> DimasGanteng
        BossPhaseManager bossManager = EnemyFactory.createSequentialBossManager(map);
        Boss currentBoss = bossManager.getActiveBoss();
        assertTrue(currentBoss instanceof Hades);

        System.out.println("\n[2] BOSS 1 MUNCUL: " + currentBoss.getClass().getSimpleName()
                + " | HP: " + currentBoss.getHealth() + " | Simbol: '" + currentBoss.getSymbol() + "'");

        // Simulasikan aura Vulnerable (berkedip v <-> V) & Fase 2 (@ <-> B) pada Hades
        currentBoss.activateVulnerability(4.0);
        System.out.println(" - Aura Vulnerable (t=0.0s): '" + currentBoss.getSymbol() + "'");
        currentBoss.update(0.3, ctx);
        System.out.println(" - Aura Vulnerable (t=0.3s): '" + currentBoss.getSymbol() + "' (berkedip)");

        currentBoss.takeDamage(4);
        currentBoss.clearVulnerability();
        System.out.println(" - Masuk Fase 2 (HP=" + currentBoss.getHealth() + ") | Aura Enraged: '" + currentBoss.getSymbol() + "'");

        // Kalahkan Hades untuk memicu kemunculan DimasGanteng
        System.out.println("\n[3] MENGALAHKAN HADES...");
        currentBoss.activateVulnerability(4.0);
        currentBoss.takeDamage(4);
        currentBoss.update(0.1, ctx); // memicu pemberian skor Hades (+500)
        assertFalse(currentBoss.isAlive());
        assertTrue(bossManager.isSecretBossSpawned());
        System.out.println(" - Skor sementara setelah Hades kalah: " + ctx.getScore());

        // 3. Verifikasi Kemunculan DimasGanteng
        Boss finalBoss = bossManager.getActiveBoss();
        assertTrue(finalBoss instanceof DimasGanteng);
        System.out.println("\n[4] TRUE FINAL BOSS BANGKIT: " + finalBoss.getClass().getSimpleName()
                + " | HP: " + finalBoss.getHealth() + " | Posisi: " + finalBoss.getPosition()
                + " | Simbol: '" + finalBoss.getSymbol() + "'");

        // Uji semua 4 jurus DimasGanteng
        AttackPattern bfsWave = new BfsHeatSeekerAttack();
        AttackPattern shadowBlink = new ShadowBlinkSlashAttack();
        AttackPattern checkerboard = new CheckerboardResonanceAttack();
        AttackPattern combo = new CompositeComboAttack("Ultimate Combo", List.of(shadowBlink, bfsWave));

        System.out.println("\n[5] UJI AREA 4 JURUS DIMASGANTENG (Target Player di " + playerPos + "):");
        System.out.println(" - " + bfsWave.getName() + " (Fase 1): "
                + bfsWave.computeTargetTiles(finalBoss.getPosition(), Direction.LEFT, players, 1, ctx).size() + " tile");
        System.out.println(" - " + shadowBlink.getName() + " (Fase 2): "
                + shadowBlink.computeTargetTiles(finalBoss.getPosition(), Direction.LEFT, players, 2, ctx).size() + " tile");
        System.out.println(" - " + checkerboard.getName() + " (Fase 1): "
                + checkerboard.computeTargetTiles(finalBoss.getPosition(), Direction.LEFT, players, 1, ctx).size() + " tile");
        System.out.println(" - " + combo.getName() + " (Fase 2): "
                + combo.computeTargetTiles(finalBoss.getPosition(), Direction.LEFT, players, 2, ctx).size() + " tile");

        // Simulasikan DimasGanteng masuk Fase 2 (HP <= 5) & dikalahkan
        finalBoss.activateVulnerability(4.0);
        finalBoss.takeDamage(5);
        finalBoss.clearVulnerability();
        System.out.println("\n[6] DIMASGANTENG FASE 2 (HP=" + finalBoss.getHealth() + ") | Aura Menyala: '" + finalBoss.getSymbol() + "'");

        finalBoss.activateVulnerability(4.0);
        finalBoss.takeDamage(5);
        finalBoss.update(0.1, ctx); // memicu pemberian skor DimasGanteng (+1000)
        assertTrue(bossManager.isAllBossesDefeated());
        System.out.println("[7] SEMUA BOSS DIKALAHKAN! Total Skor Akhir: " + ctx.getScore());
        System.out.println("============================================================");
    }
}