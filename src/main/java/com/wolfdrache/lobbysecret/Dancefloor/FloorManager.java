package com.wolfdrache.lobbysecret.Dancefloor;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Player;
import org.bukkit.block.data.Lightable;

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
        int item = ThreadLocalRandom.current().nextInt(size);
        int i = 0;
        for (FloorMode floorMode : floorModes) {
            if (i == item) return floorMode;
            i++;
        }
        return null;
    }

    public void doFloorAction(FloorData data, FloorMode mode) {
        switch (mode) {
            case RANDOM -> doRandom(data);
            case CHECKERBOARD -> doCheckerboard(data);
            case CENTER_OUT -> doCenterOut(data);
            case CENTER_IN -> doCenterIn(data);
            case CROSS -> doCross(data);
            default -> doRandom(data);
        }

        resetFloor(data);
    }

    private void lightLamp(Location blockLocation, boolean lit) {
        Block block = blockLocation.getBlock();
        lightLamp(block, lit);
    }
    private void lightLamp(Block block, boolean lit) {
        if (block.getType() != Material.REDSTONE_LAMP) {
            block.setType(Material.REDSTONE_LAMP);
        }

        BlockData blockData = block.getBlockData();
        if (blockData instanceof Lightable lightable) {
            lightable.setLit(lit);
            block.setBlockData(lightable);
        }
    }

    private void resetFloor(FloorData data) {
        for (Location blockLocation : data.activeLamps) {
            lightLamp(blockLocation, false);
        }
        data.activeLamps.clear();
    }

    private void doRandom(FloorData data) {
        for (int reapeat = 0; reapeat < 10; reapeat++) {
            data.activeLamps.clear();
            for (int i = data.area.cornerMin.getBlockX(); i <= data.area.cornerMax.getBlockX(); i++) {
                for (int j = data.area.cornerMin.getBlockZ(); j <= data.area.cornerMax.getBlockZ(); j++) {
                    Location blockLocation = new Location(data.area.cornerMin.getWorld(), i, data.area.cornerMin.getBlockY(), j);
                    boolean lit = ThreadLocalRandom.current().nextBoolean();
                    lightLamp(blockLocation, lit);
                    if (lit) {
                        data.activeLamps.add(blockLocation);
                    }
                }
            }
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void doCheckerboard(FloorData data) {
        boolean startWithBlack = true; // or false depending on your checkerboard pattern preference
        for (int reapeat = 0; reapeat < 10; reapeat++) {
            data.activeLamps.clear();
            for (int i = data.area.cornerMin.getBlockX(); i <= data.area.cornerMax.getBlockX(); i++) {
                for (int j = data.area.cornerMin.getBlockZ(); j <= data.area.cornerMax.getBlockZ(); j++) {
                    Location blockLocation = new Location(data.area.cornerMin.getWorld(), i, data.area.cornerMin.getBlockY(), j);
                    boolean lit = (i + j) % 2 == 0 ? startWithBlack : !startWithBlack;
                    lightLamp(blockLocation, lit);
                    if (lit) {
                        data.activeLamps.add(blockLocation);
                    }
                }
            }
            startWithBlack = !startWithBlack;
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void doCenterOut(FloorData data) {
        int repetitions = ThreadLocalRandom.current().nextInt(1, 4);
        for (int r = 0; r < repetitions; r++) {
            int distanceCenter = 0; // Initial distance from the center
            while (true) {
                resetFloor(data);

                Location cornerCircle1 = new Location(data.area.center.getWorld(), data.area.center.getBlockX() - (distanceCenter/2), data.area.center.getBlockY(), data.area.center.getBlockZ() - (distanceCenter/2));
                Location cornerCircle2 = new Location(data.area.center.getWorld(), data.area.center.getBlockX() - (distanceCenter/2), data.area.center.getBlockY(), data.area.center.getBlockZ() + (distanceCenter/2));
                Location cornerCircle3 = new Location(data.area.center.getWorld(), data.area.center.getBlockX() + (distanceCenter/2), data.area.center.getBlockY(), data.area.center.getBlockZ() - (distanceCenter/2));
                Location cornerCircle4 = new Location(data.area.center.getWorld(), data.area.center.getBlockX() + (distanceCenter/2), data.area.center.getBlockY(), data.area.center.getBlockZ() + (distanceCenter/2));
                if (!data.area.isInside(cornerCircle4) && !data.area.isInside(cornerCircle3) && !data.area.isInside(cornerCircle2) && !data.area.isInside(cornerCircle1)) {
                    break;
                }

                for (int i = data.area.center.getBlockX() - distanceCenter; i <= data.area.center.getBlockX() + distanceCenter; i++) {
                    for (int j = data.area.center.getBlockZ() - distanceCenter; j <= data.area.center.getBlockZ() + distanceCenter; j++) {
                        Location blockLocation = new Location(data.area.center.getWorld(), i, data.area.center.getBlockY(), j);
                        if (!data.area.isInside(blockLocation)) {
                            continue;
                        }
                        lightLamp(blockLocation, true);
                        data.activeLamps.add(blockLocation);
                    }
                }

                distanceCenter++;
                try {
                    Thread.sleep(250);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void doCenterIn(FloorData data) {
        int repetitions = ThreadLocalRandom.current().nextInt(1, 4);
        for (int r = 0; r < repetitions; r++) {
            int distanceCenter = 0;
            while (true) {
                resetFloor(data);
                
                Location corner1 = new Location(data.area.center.getWorld(), data.area.center.getBlockX() - distanceCenter, data.area.center.getBlockY(), data.area.center.getBlockZ() - distanceCenter);
                Location corner2 = new Location(data.area.center.getWorld(), data.area.center.getBlockX() - distanceCenter, data.area.center.getBlockY(), data.area.center.getBlockZ() + distanceCenter);
                Location corner3 = new Location(data.area.center.getWorld(), data.area.center.getBlockX() + distanceCenter, data.area.center.getBlockY(), data.area.center.getBlockZ() - distanceCenter);
                Location corner4 = new Location(data.area.center.getWorld(), data.area.center.getBlockX() + distanceCenter, data.area.center.getBlockY(), data.area.center.getBlockZ() + distanceCenter);
                if (!data.area.isInside(corner1) && !data.area.isInside(corner2) && !data.area.isInside(corner3) && !data.area.isInside(corner4)) {
                    break;
                }

                for (int i = data.area.cornerMin.getBlockX(); i <= data.area.cornerMax.getBlockX(); i++) {
                    for (int j = data.area.cornerMin.getBlockZ(); j <= data.area.cornerMax.getBlockZ(); j++) {
                        Location blockLocation = new Location(data.area.center.getWorld(), i, data.area.center.getBlockY(), j);
                        if (!data.area.isInside(blockLocation)) {
                            continue;
                        }
                        lightLamp(blockLocation, true);
                        data.activeLamps.add(blockLocation);
                    }
                }

                for (int i = data.area.center.getBlockX() - distanceCenter; i <= data.area.center.getBlockX() + distanceCenter; i++) {
                    for (int j = data.area.center.getBlockZ() - distanceCenter; j <= data.area.center.getBlockZ() + distanceCenter; j++) {
                        Location blockLocation = new Location(data.area.center.getWorld(), i, data.area.center.getBlockY(), j);
                        if (!data.area.isInside(blockLocation)) {
                            continue;
                        }
                        lightLamp(blockLocation, false);
                        data.activeLamps.remove(blockLocation);
                    }
                }

                distanceCenter++;
                try {
                    Thread.sleep(250);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private void doCross(FloorData data) {
        int repetitions = ThreadLocalRandom.current().nextInt(1, 4);
        for (int r = 0; r < repetitions; r++) {
            int distanceBorder = 0; // Initial distance from the center
            while (data.area.cornerMin.getBlockX() + distanceBorder <= data.area.center.getBlockX() &&
                   data.area.cornerMin.getBlockZ() + distanceBorder <= data.area.center.getBlockZ()) {
                resetFloor(data);
                for (int i = data.area.cornerMin.getBlockX(); i <= data.area.cornerMin.getBlockX() + distanceBorder; i++) {
                    for (int j = data.area.cornerMin.getBlockZ(); j <= data.area.cornerMin.getBlockZ() + distanceBorder; j++) {
                        Location blockLocation = new Location(data.area.center.getWorld(), i, data.area.center.getBlockY(), j);
                        if (!data.area.isInside(blockLocation)) {
                            continue;
                        }
                        lightLamp(blockLocation, true);
                        data.activeLamps.add(blockLocation);
                    }
                }

                for (int i = data.area.cornerMax.getBlockX(); i <= data.area.cornerMax.getBlockX() - distanceBorder; i--) {
                    for (int j = data.area.cornerMax.getBlockZ(); j <= data.area.cornerMax.getBlockZ() - distanceBorder; j--) {
                        Location blockLocation = new Location(data.area.center.getWorld(), i, data.area.center.getBlockY(), j);
                        if (!data.area.isInside(blockLocation)) {
                            continue;
                        }
                        lightLamp(blockLocation, true);
                        data.activeLamps.add(blockLocation);
                    }
                }
                distanceBorder++;
                try {
                    Thread.sleep(250);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
