package app;

import model.Position;
import model.map.LavaTile;

public class LavaDemo {
    public static void main(String[] args) {
        LavaTile lava = new LavaTile(new Position(1, 8));
        double step = 0.5;

        System.out.println("Detik | Simbol | State    | Bahaya | Erupsi ke-");
        for (double t = 0; t <= 10; t += step) {
            System.out.printf("%5.1f |   %c    | %-8s | %-6s | %d%n",
                    t, lava.getSymbol(), lava.getState(), lava.isDangerous() ? "YA" : "-",
                    lava.getEruptionCount());
            lava.update(step);
        }
    }
}
