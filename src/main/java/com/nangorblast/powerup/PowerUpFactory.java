package com.nangorblast.powerup;

import com.nangorblast.common.Position;
import java.util.Random;

public class PowerUpFactory {
    private static final Random RANDOM = new Random();

    public static PowerUp createRandom(Position pos) {
        PowerUpType[] types = PowerUpType.values();
        PowerUpType chosen = types[RANDOM.nextInt(types.length)];
        return new PowerUp(pos, chosen);
    }

    public static PowerUp create(PowerUpType type, Position pos) {
        return new PowerUp(pos, type);
    }
}