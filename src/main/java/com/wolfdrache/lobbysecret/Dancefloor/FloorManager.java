package com.wolfdrache.lobbysecret.Dancefloor;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Bukkit;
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

    private FloorTimer floorTimer;

    public FloorManager(FileManager fileManager) {
        floors.addAll(fileManager.loadDanceFloors());
        setFloorModes();
        for (FloorData floorData : floors) {
            resetFloor(floorData);
        }
    }

    private void setFloorModes() {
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
            case WAVE_UP -> doWave(data, FloorMode.WAVE_UP);
            case WAVE_DOWN -> doWave(data, FloorMode.WAVE_DOWN);
            case WAVE_LEFT -> doWave(data, FloorMode.WAVE_LEFT);
            case WAVE_RIGHT -> doWave(data, FloorMode.WAVE_RIGHT);
            case DIAGONAL_RIGHT_UP -> doWave(data, FloorMode.DIAGONAL_RIGHT_UP);
            case DIAGONAL_RIGHT_DOWN -> doWave(data, FloorMode.DIAGONAL_RIGHT_DOWN);
            case DIAGONAL_LEFT_UP -> doWave(data, FloorMode.DIAGONAL_LEFT_UP);
            case DIAGONAL_LEFT_DOWN -> doWave(data, FloorMode.DIAGONAL_LEFT_DOWN);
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
            Bukkit.getScheduler().runTaskLater(null, () -> {}, 10); // 10 ticks = 500ms assuming 20 ticks per second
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
            Bukkit.getScheduler().runTaskLater(null, () -> {}, 10); // 10 ticks = 500ms assuming 20 ticks per second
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
                Bukkit.getScheduler().runTaskLater(null, () -> {}, 5); // 5 ticks = 250ms assuming 20 ticks per second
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
                Bukkit.getScheduler().runTaskLater(null, () -> {}, 5); // 5 ticks = 250ms assuming 20 ticks per second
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
                Bukkit.getScheduler().runTaskLater(null, () -> {}, 5); // 5 ticks = 250ms assuming 20 ticks per second
            }
        }
    }

    private void doWave(FloorData data, FloorMode mode) {
        int repetitions = ThreadLocalRandom.current().nextInt(6);

        int minX = data.area.cornerMin.getBlockX();
        int maxX = data.area.cornerMax.getBlockX();
        int minZ = data.area.cornerMin.getBlockZ();
        int maxZ = data.area.cornerMax.getBlockZ();
        for (int r = 0; r < repetitions; r++) {
            resetFloor(data);
            int maxDistance;

            switch (mode) {
                case WAVE_RIGHT:
                case WAVE_LEFT:
                    maxDistance = maxX - minX;
                    break;
                case WAVE_UP:
                case WAVE_DOWN:
                    maxDistance = maxZ - minZ;
                    break;
                case DIAGONAL_RIGHT_UP:
                case DIAGONAL_RIGHT_DOWN:
                case DIAGONAL_LEFT_UP:
                case DIAGONAL_LEFT_DOWN:
                    maxDistance = (maxX - minX) + (maxZ - minZ);
                    break;
                default:
                    return;
            }

            for (int distance = 0; distance <= maxDistance; distance++) {
                for (int x = minX; x <= maxX; x++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        Location location = new Location(data.area.center.getWorld(), x, data.area.center.getBlockY(), z);
                        if (!data.area.isInside(location)) {
                            continue;
                        }

                        int waveDistance = getWaveDistance(mode, x, z, minX, maxX, minZ, maxZ);

                        // Light everything up to the current wave
                        if (waveDistance <= distance) {
                            lightLamp(location, true);
                            data.activeLamps.add(location);
                        }
                    }
                }
                Bukkit.getScheduler().runTaskLater(null, () -> {}, 5); // 5 ticks = 250ms assuming 20 ticks per second
            }
        }
    }

    private int getWaveDistance(FloorMode mode, int x, int z, int minX, int maxX, int minZ, int maxZ) {
        switch (mode) {
            // Z decreases when moving "up"
            case WAVE_UP:
                return maxZ - z;
            // Z increases when moving "down"
            case WAVE_DOWN:
                return z - minZ;
            // X decreases when moving "left"
            case WAVE_LEFT:
                return maxX - x;
            // X increases when moving "right"
            case WAVE_RIGHT:
                return x - minX;
            // ↗ Right + Up
            case DIAGONAL_RIGHT_UP:
                return (x - minX) + (maxZ - z);
            // ↘ Right + Down
            case DIAGONAL_RIGHT_DOWN:
                return (x - minX) + (z - minZ);
            // ↖ Left + Up
            case DIAGONAL_LEFT_UP:
                return (maxX - x) + (maxZ - z);
            // ↙ Left + Down
            case DIAGONAL_LEFT_DOWN:
                return (maxX - x) + (z - minZ);
            default:
                return 0;
        }
    }

    public void setFloorTimer(FloorTimer floorTimer) {
        this.floorTimer = floorTimer;
    }
    public void startTimers() {
        if (floorTimer != null) {
            for (FloorData floorData : floors) {
                floorTimer.startFloorDetection(floorData);
            }
        }
    }

    public void stopTimers() {
        if (floorTimer != null) {
            for (FloorData floorData : floors) {
                floorTimer.stopFloorDetection(floorData);
                resetFloor(floorData);
            }
        }
    }
}
