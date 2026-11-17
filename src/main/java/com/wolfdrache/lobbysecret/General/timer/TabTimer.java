package com.wolfdrache.lobbysecret.General.timer;

import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.General.ui.LobbyScoreBoard;
import com.wolfdrache.lobbysecret.General.ui.LobbyTab;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitTask;

public class TabTimer {
    private final World world;
    private BukkitTask tabUpdateTask;
    private final LobbyTab lobbyTab;
    private final LobbyScoreBoard lobbyScoreBoard;

    public TabTimer(LobbyTab lobbyTab, LobbyScoreBoard lobbyScoreBoard) {
        this.world = LobbySecret.getInstance().getServer().getWorld("world");
        this.lobbyTab = lobbyTab;
        this.lobbyScoreBoard = lobbyScoreBoard;
        startTabUpdateTask();
    }
    
    public void startTabUpdateTask() {
        tabUpdateTask = Bukkit.getServer().getScheduler().runTaskTimer(LobbySecret.getInstance(), () -> {
            lobbyTab.updateTab(world);
            lobbyScoreBoard.updateScoreBoard(world);
        }, 0L, 2L); // Update every 0.1 seconds (2 ticks)
    }

    public void stop() {
        if (tabUpdateTask != null) {
            tabUpdateTask.cancel();
            tabUpdateTask = null;
        }
    }
}
