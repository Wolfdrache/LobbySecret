package com.wolfdrache.lobbysecret.Dancefloor;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import com.wolfdrache.lobbysecret.LobbySecret;

public class FloorTimer {

    private final FloorManager floorManager;
    private final LobbySecret plugin;

    private final Map<FloorData, BukkitTask> floorTasks = new HashMap<>();

    public FloorTimer(FloorManager floorManager, LobbySecret plugin) {
        this.floorManager = floorManager;
        this.plugin = plugin;
    }

    public void startFloorDetection(FloorData floorData) {
        if (floorData == null) {
            return;
        }

        BukkitTask oldTask = floorTasks.get(floorData);

        if (oldTask != null) {
            oldTask.cancel();
        }

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(
            plugin,
            () -> detectPlayerOnFloor(floorData),
            0L,
            20L
        );

        floorTasks.put(floorData, task);
    }

    public void stopFloorDetection(FloorData floorData) {
        if (floorData == null) {
            return;
        }

        BukkitTask task = floorTasks.get(floorData);

        if (task != null) {
            task.cancel();
            floorTasks.remove(floorData);
        }
    }

    private void detectPlayerOnFloor(FloorData floorData) {
        if (floorManager.isPlayerInDetection(floorData)) {
            startDanceFloor(floorData);
        }
    }

    private void startDanceFloor(FloorData floorData) {
        stopFloorDetection(floorData);

        /*
         * FloorManager handles:
         * - weighted random selection
         * - preventing immediate repetition
         * - transition/reset
         */
        FloorMode floorMode = floorManager.getRandomFloorMode(floorData);

        if (floorMode == null) {
            startFloorDetection(floorData);
            return;
        }

        floorManager.doFloorAction(
            floorData,
            floorMode,
            () -> {
                if (floorManager.isPlayerInDetection(floorData)) {
                    startDanceFloor(floorData);
                } else {
                    startFloorDetection(floorData);
                }
            }
        );
    }

    public void startTimers() {

        for (FloorData floor : floorManager.floors) {
            startFloorDetection(floor);
        }
    }

    public void stopTimers() {

        for (FloorData floor : floorManager.floors) {
            stopFloorDetection(floor);
        }
    }
}