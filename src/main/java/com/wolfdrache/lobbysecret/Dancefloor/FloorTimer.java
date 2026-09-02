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
        BukkitTask task = floorTasks.get(floorData);
        if (task != null) {
            task.cancel();
        }
        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            detectPlayerOnFloor(floorData);
        }, 0L, 20L);
        floorTasks.put(floorData, task);
    }

    public void stopFloorDetection(FloorData floorData) {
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

        FloorMode floorMode = floorManager.getRandomFloorMode();
        if (floorMode != null) {
            floorManager.doFloorAction(floorData, floorMode, () -> {
                if (floorManager.isPlayerInDetection(floorData))
                    startDanceFloor(floorData);
                else
                    startFloorDetection(floorData);
            });
        }
    }
}
