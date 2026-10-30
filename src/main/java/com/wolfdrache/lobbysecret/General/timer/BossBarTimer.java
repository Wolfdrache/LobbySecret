package com.wolfdrache.lobbysecret.General.timer;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.General.ui.LobbyBossBar;

public class BossBarTimer {
    private final LobbyBossBar allBossBars;

    private BukkitTask bossBarTask;
    private int currentTime = 0;

    public BossBarTimer(LobbyBossBar allBossBars) {
        this.allBossBars = allBossBars;
    }

    public void startBossBarTask() {
        if (bossBarTask != null) stop();
        bossBarTask = Bukkit.getScheduler().runTaskTimer(LobbySecret.getInstance(), () -> updateBossBar(), 0L, 20L);
    }

    private void updateBossBar() {
        currentTime--;
        if (currentTime <= 0) {
            LobbyBossBar.LobbyBarData nextBar = allBossBars.setNextBossBar();
            if (nextBar != null) {
                currentTime = nextBar.time;
            } else {
                stop();
            }
        }
    }

    public void stop() {
        if (bossBarTask != null) {
            bossBarTask.cancel();
            bossBarTask = null;
        }
    }
}
