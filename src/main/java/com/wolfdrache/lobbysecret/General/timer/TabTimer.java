package com.wolfdrache.lobbysecret.General.timer;

import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.General.ui.LobbyTab;

import org.bukkit.World;
import org.bukkit.scheduler.BukkitTask;

public class TabTimer {
    private final LobbySecret plugin;
    private final World world;
    private BukkitTask tabUpdateTask;

    public TabTimer(LobbySecret plugin) {
        this.plugin = plugin;
        this.world = plugin.getServer().getWorld("world"); // Replace "world" with your world name if different
        startTabUpdateTask();
    }
    
    public void startTabUpdateTask() {
        tabUpdateTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            LobbyTab.updateTab(world, plugin);
        }, 0L, 2L); // Update every second (20 ticks)
    }

    public void stop() {
        if (tabUpdateTask != null) {
            tabUpdateTask.cancel();
            tabUpdateTask = null;
        }
    }
}
