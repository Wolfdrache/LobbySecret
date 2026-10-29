package com.wolfdrache.lobbysecret.General.timer;

import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.General.ui.LobbyTab;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitTask;

public class TabTimer {
    private final World world;
    private BukkitTask tabUpdateTask;

    public TabTimer() {
        this.world = LobbySecret.getInstance().getServer().getWorld("world"); // Replace "world" with your world name if different
        startTabUpdateTask();
    }
    
    public void startTabUpdateTask() {
        tabUpdateTask = Bukkit.getServer().getScheduler().runTaskTimer(LobbySecret.getInstance(), () -> {
            LobbyTab.updateTab(world);
        }, 0L, 2L); // Update every second (20 ticks)
    }

    public void stop() {
        if (tabUpdateTask != null) {
            tabUpdateTask.cancel();
            tabUpdateTask = null;
        }
    }
}
