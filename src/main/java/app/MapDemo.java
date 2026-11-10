package app;

import model.map.GameMap;
import model.map.InvalidMapException;
import model.map.LavaTile;
import model.map.MapLoader;
import model.map.MapValidator;

import java.io.IOException;
import java.nio.file.Path;

public class MapDemo {
    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "config/red_mountain.txt";
        try {
            GameMap map = new MapLoader().load(Path.of(file));
            new MapValidator().validate(map);
            System.out.print(map.render());
            System.out.println("Map valid!");
            System.out.println("Spawn player : " + map.getPlayerSpawn());
            System.out.println("Spawn enemy  : " + map.getEnemySpawns().size() + " titik");
            System.out.println("Spawn boss   : " + map.getBossSpawn());
            System.out.println("Exit         : " + map.getExit());
            System.out.println("Jumlah Lava  : " + map.getTilesOfType(LavaTile.class).size());
        } catch (IOException e) {
            System.out.println("File map tidak bisa dibaca: " + e.getMessage());
        } catch (InvalidMapException e) {
            System.out.println("Map tidak valid: " + e.getMessage());
        }
    }
}
