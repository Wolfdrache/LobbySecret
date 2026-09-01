package com.wolfdrache.lobbysecret.Dancefloor;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.General.manager.FileManager;

public class FloorManager {

    private final Set<FloorData> floors = new HashSet<>();

    private final Set<FloorMode> floorModes = new HashSet<>();

    public FloorManager(FileManager fileManager) {
        floors.addAll(fileManager.loadDanceFloors());
        setFloors();
    }

    private void setFloors() {
        for (FloorMode floorMode : FloorMode.values()) {
            floorModes.add(floorMode);
        }
    }

    public boolean isPlayerInDetection(FloorData floorData) {
        for (Player player : floorData.detectionArea.cornerMax.getWorld().getPlayers()) {
            if (floorData.detectionArea.isInside(player.getLocation())) {
                return true;
            }
        }
        return false;
    }

    public FloorMode getRandomFloorMode() {
        int size = floorModes.size();
        int item = (int) (Math.random() * size);
        int i = 0;
        for (FloorMode floorMode : floorModes) {
            if (i == item) return floorMode;
            i++;
        }
        return null;
    }

    public void doFloorAction(FloorData floorData, FloorMode floorMode) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'doFloorAction'");
    }
}
