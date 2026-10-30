package com.wolfdrache.lobbysecret.General.ui;

import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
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

    private static final BossBar buildModeBossBar = Bukkit.createBossBar("§4Build Mode", BarColor.RED, BarStyle.SOLID);

    private static List<LobbyBarData> bossBars;

    private static int currentIndex = 0;
    private static World world;

    private static LobbyBarData currentBar;

    public LobbyBossBar(FileManager fileManager) {
        bossBars = fileManager.loadBossBars();
        world = Bukkit.getWorld("world");
    }

    public static LobbyBarData setNextBossBar() {
        if (bossBars.isEmpty()) return null;
        if (currentBar != null) {
            for (Player player : world.getPlayers()) {
                currentBar.bossBar.removePlayer(player);
            }
        }
        currentIndex = (currentIndex + 1) % bossBars.size();
        currentBar = bossBars.get(currentIndex);
        for (Player player : world.getPlayers()) {
            currentBar.bossBar.addPlayer(player);
        }
        return currentBar;
    }

    public static void showCurrentBossBar(Player player) {
        if (bossBars.isEmpty()) return;
        if (currentBar == null) {
            currentBar = bossBars.get(currentIndex);
        }
        currentBar.bossBar.addPlayer(player);
    }

    public static void hideCurrentBossBar(Player player) {
        if (bossBars.isEmpty() || currentBar == null) return;
        currentBar.bossBar.removePlayer(player);
    }

    public static void showBuildModeBossBar(Player player) {
        buildModeBossBar.addPlayer(player);
    }
    
    public static void hideBuildModeBossBar(Player player) {
        buildModeBossBar.removePlayer(player);
    }
}
