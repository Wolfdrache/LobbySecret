package com.wolfdrache.lobbysecret.MinecartRoad;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.bukkit.Location;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.General.manager.FileManager;

public class RoadManager {
    public final String ROAD_MINECART_TAG = "RoadMinecart";

    public final Set<RoadModel> roads = new HashSet<>();
    public final Map<Player, RoadModel> activeRides = new HashMap<>();

    public RoadManager(FileManager fileManager) {
        this.roads.addAll(fileManager.loadMinecartRoads());
    }

    public RoadModel getRoad(Location location) {
        for (RoadModel road : roads) {
            if (road.button().toBlockLocation().equals(location.toBlockLocation())) {
                return road;
            }
        }
        return null;
    }

    public void startRide(RoadModel road, Player player) {
        Minecart minecart = road.start().getWorld().spawn(road.start(), Minecart.class);
        minecart.addPassenger(player);
        minecart.setInvulnerable(true);
        minecart.addScoreboardTag(ROAD_MINECART_TAG);
        activeRides.put(player, road);
    }
}
