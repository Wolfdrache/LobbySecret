package com.wolfdrache.lobbysecret.General.gadgets.Pets;

import com.wolfdrache.lobbysecret.LobbySecret;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class PetFollowTimer {
    private static class TimerData {
        public final Player player;
        public final BukkitTask task;
        public int timeOutOfSight = 0;
        public TimerData(Player player, BukkitTask task) {
            this.player = player;
            this.task = task;
        }
    }
    private final Map<Mob, TimerData> followTasks = new HashMap<>();

    public void start(Mob mob, Player player) {
        if (followTasks.containsKey(mob)) {
            followTasks.get(mob).task.cancel();
        }
        BukkitTask task = mob.getServer().getScheduler().runTaskTimer(LobbySecret.getInstance(), () -> {
            if (mob.isDead() || !player.isOnline() || !mob.getWorld().equals(player.getWorld())) {
                stop(mob);
                return;
            }
            if (mob.hasLineOfSight(player)) {
                followTasks.get(mob).timeOutOfSight = 0;
            } else {
                followTasks.get(mob).timeOutOfSight++;
                if (followTasks.get(mob).timeOutOfSight >= 5) {
                    mob.teleport(player.getLocation().add(0, 1, 0));
                    mob.getPathfinder().stopPathfinding();
                    return;
                }
            }
            if (mob.getLocation().distance(player.getLocation()) <= 5) {
                mob.getPathfinder().stopPathfinding();
            } else if (mob.getLocation().distance(player.getLocation()) >= 15) {
                if (player.isOnGround()) {
                    mob.teleport(player.getLocation().add(0, 1, 0));
                    mob.getPathfinder().stopPathfinding();
                } else {
                    mob.getPathfinder().moveTo(player, 1.2);
                }
            } else {
                mob.getPathfinder().moveTo(player, 1.0);
            }
        }, 0L, 20L);
        followTasks.put(mob, new TimerData(player, task));
    }

    public void stop(Mob mob) {
        if (followTasks.containsKey(mob)) {
            followTasks.get(mob).task.cancel();
            followTasks.remove(mob);
            mob.remove();
        }
    }
}
