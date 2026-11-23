package com.wolfdrache.lobbysecret.General.gadgets.Titles;

import com.wolfdrache.lobbysecret.LobbySecret;
import org.bukkit.Bukkit;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class TitleTimer {
    private static class TimerData {
        public final ArmorStand displayTitle;
        public final BukkitTask task;

        public TimerData(ArmorStand displayTitle, BukkitTask task) {
            this.displayTitle = displayTitle;
            this.task = task;
        }
    }

    private final Map<Player, TimerData> titleTasks = new HashMap<>();

    public void start(Player player, ArmorStand armorStand) {
        if (titleTasks.containsKey(player)) {
            titleTasks.get(player).task.cancel();
        }
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(LobbySecret.getInstance(), () -> {
            if (armorStand.isDead() || !player.isOnline() || !armorStand.getWorld().equals(player.getWorld())) {
                stop(player);
                return;
            }
            armorStand.teleport(player.getLocation().add(0, 2.1, 0));
        }, 0L, 1L);
        titleTasks.put(player, new TimerData(armorStand, task));
    }

    private void stop(Player player) {
        if (titleTasks.containsKey(player)) {
            titleTasks.get(player).task.cancel();
            TimerData data = titleTasks.remove(player);
            if (data.displayTitle != null && !data.displayTitle.isDead()) {
                data.displayTitle.remove();
            }
        }
    }
}
