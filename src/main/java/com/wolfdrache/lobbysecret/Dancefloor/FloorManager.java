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
import com.wolfdrache.lobbysecret.LobbySecret;

public class FloorManager {

    private final Set<FloorData> floors = new HashSet<>();

    private final Set<FloorMode> floorModes = new HashSet<>();

    private FloorTimer floorTimer;
    private final LobbySecret plugin;

    public FloorManager(FileManager fileManager, LobbySecret plugin) {
        this.plugin = plugin;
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

    public void doFloorAction(FloorData data, FloorMode mode, Runnable onDone) {
        switch (mode) {
            case RANDOM -> doRandom(data, 10, onDone);
            case CHECKERBOARD -> doCheckerboard(data, 10, true, onDone);
            case CENTER_OUT -> doCenterOut(data, ThreadLocalRandom.current().nextInt(1, 4), 0, onDone);
            case CENTER_IN -> doCenterIn(data, ThreadLocalRandom.current().nextInt(1, 4), 0, onDone);
            case CROSS -> doCross(data, ThreadLocalRandom.current().nextInt(1, 4), 0, onDone);
            case WAVE_UP -> doWave(data, FloorMode.WAVE_UP, ThreadLocalRandom.current().nextInt(1, 7), 0, onDone);
            case WAVE_DOWN -> doWave(data, FloorMode.WAVE_DOWN, ThreadLocalRandom.current().nextInt(1, 7), 0, onDone);
            case WAVE_LEFT -> doWave(data, FloorMode.WAVE_LEFT, ThreadLocalRandom.current().nextInt(1, 7), 0, onDone);
            case WAVE_RIGHT -> doWave(data, FloorMode.WAVE_RIGHT, ThreadLocalRandom.current().nextInt(1, 7), 0, onDone);
            case DIAGONAL_RIGHT_UP -> doWave(data, FloorMode.DIAGONAL_RIGHT_UP, ThreadLocalRandom.current().nextInt(1, 7), 0, onDone);
            case DIAGONAL_RIGHT_DOWN -> doWave(data, FloorMode.DIAGONAL_RIGHT_DOWN, ThreadLocalRandom.current().nextInt(1, 7), 0, onDone);
            case DIAGONAL_LEFT_UP -> doWave(data, FloorMode.DIAGONAL_LEFT_UP, ThreadLocalRandom.current().nextInt(1, 7), 0, onDone);
            case DIAGONAL_LEFT_DOWN -> doWave(data, FloorMode.DIAGONAL_LEFT_DOWN, ThreadLocalRandom.current().nextInt(1, 7), 0, onDone);
            default -> doRandom(data, 10, onDone);
        }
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

    private void doRandom(FloorData data, int remainingRepeats, Runnable onDone) {
        if (remainingRepeats <= 0) {
            resetFloor(data);
            onDone.run();
            return;
        }
        resetFloor(data);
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
        Bukkit.getScheduler().runTaskLater(plugin, () -> doRandom(data, remainingRepeats - 1, onDone), 10L);
    }

    private void doCheckerboard(FloorData data, int remainingRepeats, boolean startWithLit, Runnable onDone) {
        if (remainingRepeats <= 0) {
            resetFloor(data);
            onDone.run();
            return;
        }
        resetFloor(data);
        for (int i = data.area.cornerMin.getBlockX(); i <= data.area.cornerMax.getBlockX(); i++) {
            for (int j = data.area.cornerMin.getBlockZ(); j <= data.area.cornerMax.getBlockZ(); j++) {
                Location blockLocation = new Location(data.area.cornerMin.getWorld(), i, data.area.cornerMin.getBlockY(), j);
                boolean lit = (i + j) % 2 == 0 ? startWithLit : !startWithLit;
                lightLamp(blockLocation, lit);
                if (lit) {
                    data.activeLamps.add(blockLocation);
                }
            }
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> doCheckerboard(data, remainingRepeats - 1, !startWithLit, onDone), 10L);
    }

    private void doCenterOut(FloorData data, int remainingReps, int step, Runnable onDone) {
        int maxStep = Math.max(
            data.area.cornerMax.getBlockX() - data.area.center.getBlockX(),
            data.area.cornerMax.getBlockZ() - data.area.center.getBlockZ()
        );
        if (step > maxStep) {
            resetFloor(data);
            if (remainingReps > 1) {
                doCenterOut(data, remainingReps - 1, 0, onDone);
            } else {
                onDone.run();
            }
            return;
        }
        resetFloor(data);
        int cx = data.area.center.getBlockX();
        int cz = data.area.center.getBlockZ();
        for (int i = cx - step; i <= cx + step; i++) {
            for (int j = cz - step; j <= cz + step; j++) {
                Location blockLocation = new Location(data.area.center.getWorld(), i, data.area.center.getBlockY(), j);
                if (!data.area.isInside(blockLocation)) continue;
                lightLamp(blockLocation, true);
                data.activeLamps.add(blockLocation);
            }
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> doCenterOut(data, remainingReps, step + 1, onDone), 5L);
    }

    // Sweeps a ring of light from the outside of the floor inward toward the center.
    private void doCenterIn(FloorData data, int remainingReps, int step, Runnable onDone) {
        int maxStep = Math.max(
            data.area.cornerMax.getBlockX() - data.area.center.getBlockX(),
            data.area.cornerMax.getBlockZ() - data.area.center.getBlockZ()
        );
        if (step > maxStep) {
            resetFloor(data);
            if (remainingReps > 1) {
                doCenterIn(data, remainingReps - 1, 0, onDone);
            } else {
                onDone.run();
            }
            return;
        }
        resetFloor(data);
        int cx = data.area.center.getBlockX();
        int cz = data.area.center.getBlockZ();
        int ringDist = maxStep - step; // the wave front moves from edge toward center
        for (int i = data.area.cornerMin.getBlockX(); i <= data.area.cornerMax.getBlockX(); i++) {
            for (int j = data.area.cornerMin.getBlockZ(); j <= data.area.cornerMax.getBlockZ(); j++) {
                Location blockLocation = new Location(data.area.center.getWorld(), i, data.area.center.getBlockY(), j);
                if (!data.area.isInside(blockLocation)) continue;
                // Light blocks at or beyond the current ring distance from center
                if (Math.abs(i - cx) >= ringDist || Math.abs(j - cz) >= ringDist) {
                    lightLamp(blockLocation, true);
                    data.activeLamps.add(blockLocation);
                }
            }
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> doCenterIn(data, remainingReps, step + 1, onDone), 5L);
    }

    // Grows a cross (+ shape) from the center outward along the center row and column.
    private void doCross(FloorData data, int remainingReps, int step, Runnable onDone) {
        int maxStep = Math.max(
            data.area.cornerMax.getBlockX() - data.area.center.getBlockX(),
            data.area.cornerMax.getBlockZ() - data.area.center.getBlockZ()
        );
        if (step > maxStep) {
            resetFloor(data);
            if (remainingReps > 1) {
                doCross(data, remainingReps - 1, 0, onDone);
            } else {
                onDone.run();
            }
            return;
        }
        resetFloor(data);
        int cx = data.area.center.getBlockX();
        int cz = data.area.center.getBlockZ();
        for (int i = data.area.cornerMin.getBlockX(); i <= data.area.cornerMax.getBlockX(); i++) {
            for (int j = data.area.cornerMin.getBlockZ(); j <= data.area.cornerMax.getBlockZ(); j++) {
                Location blockLocation = new Location(data.area.center.getWorld(), i, data.area.center.getBlockY(), j);
                if (!data.area.isInside(blockLocation)) continue;
                boolean onRow = (j == cz && Math.abs(i - cx) <= step);
                boolean onCol = (i == cx && Math.abs(j - cz) <= step);
                if (onRow || onCol) {
                    lightLamp(blockLocation, true);
                    data.activeLamps.add(blockLocation);
                }
            }
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> doCross(data, remainingReps, step + 1, onDone), 5L);
    }

    private void doWave(FloorData data, FloorMode mode, int remainingReps, int step, Runnable onDone) {
        int minX = data.area.cornerMin.getBlockX();
        int maxX = data.area.cornerMax.getBlockX();
        int minZ = data.area.cornerMin.getBlockZ();
        int maxZ = data.area.cornerMax.getBlockZ();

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
                onDone.run();
                return;
        }

        if (step > maxDistance) {
            resetFloor(data);
            if (remainingReps > 1) {
                doWave(data, mode, remainingReps - 1, 0, onDone);
            } else {
                onDone.run();
            }
            return;
        }

        resetFloor(data);
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                Location location = new Location(data.area.center.getWorld(), x, data.area.center.getBlockY(), z);
                if (!data.area.isInside(location)) continue;
                if (getWaveDistance(mode, x, z, minX, maxX, minZ, maxZ) <= step) {
                    lightLamp(location, true);
                    data.activeLamps.add(location);
                }
            }
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> doWave(data, mode, remainingReps, step + 1, onDone), 5L);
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
