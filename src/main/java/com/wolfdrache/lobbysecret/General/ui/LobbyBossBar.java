package com.wolfdrache.lobbysecret.General.ui;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.General.manager.FileManager;

public class LobbyBossBar {
    public static class LobbyBarData {
        public final BossBar bossBar;
        public final int time;

        public LobbyBarData(BossBar bossBar, int time) {
            this.bossBar = bossBar;
            this.time = time;
        }
    }

    private final List<LobbyBarData> bossBars;

    private int currentIndex = 0;
    private final World world;

    public LobbyBossBar(FileManager fileManager) {
        this.bossBars = fileManager.loadBossBars();
        this.world = Bukkit.getWorld("world");
    }

    public LobbyBarData setNextBossBar() {
        if (bossBars.isEmpty()) return null;
        LobbyBarData currentBar = bossBars.get(currentIndex);
        currentIndex = (currentIndex + 1) % bossBars.size();
        LobbyBarData nextBar = bossBars.get(currentIndex);
        for (Player player : world.getPlayers()) {
            currentBar.bossBar.removePlayer(player);
            nextBar.bossBar.addPlayer(player);
        }
        return nextBar;
    }

    public void showCurrentBossBar(Player player) {
        if (bossBars.isEmpty()) return;
        LobbyBarData currentBar = bossBars.get(currentIndex);
        currentBar.bossBar.addPlayer(player);
    }
}
