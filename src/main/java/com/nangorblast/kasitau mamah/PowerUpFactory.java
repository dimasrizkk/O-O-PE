// TODO: tambahkan package/import (Position) sesuai repo
package com.nangorblast.powerup;

import com.nangorblast.common.Position;
import java.util.Random;

/**
 * PowerUpFactory (pola Factory)
 *
 * Tempat satu-satunya yang membuat objek PowerUp, baik acak (drop dari block) maupun jenis tertentu
 * (misalnya Remote Detonator yang harus ditaruh di posisi tetap, bukan lewat drop acak 30%).
 */
public class PowerUpFactory {
    private static final Random RANDOM = new Random();

    /**
     * createRandom
     *
     * @param pos tile tempat power-up muncul
     * @return PowerUp dengan jenis acak (kelima jenis berpeluang sama)
     */
    public static PowerUp createRandom(Position pos) {
        // TODO:
        // 1. types = PowerUpType.values()  (array berisi kelima jenis)
        // 2. pilih satu dengan RANDOM.nextInt(types.length)
        // 3. return new PowerUp(pos, jenis terpilih)
        PowerUpType[] types = PowerUpType.values();
        PowerUpType chosen = types[RANDOM.nextInt(types.length)];
        return new PowerUp(pos, chosen);
    }

    /**
     * create
     *
     * @param type jenis yang diminta
     * @param pos  tile tempat power-up muncul
     * @return PowerUp dengan jenis tertentu
     */
    public static PowerUp create(PowerUpType type, Position pos) {
        // TODO: return new PowerUp(pos, type)
        return new PowerUp(pos, type);
    }
}