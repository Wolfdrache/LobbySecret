package com.wolfdrache.lobbysecret.General.gadgets.Pets;

import com.wolfdrache.lobbysecret.LobbySecret;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;

public class PetFollowTimer {
    private static class TimerData {
        public final Mob mob;
        public final BukkitTask task;
        public int timeOutOfSight = 0;
        public TimerData(Mob mob, BukkitTask task) {
            this.mob = mob;
            this.task = task;
        }
    }
    private final Map<Player, TimerData> followTasks = new HashMap<>();

    public void start(Mob mob, Player player) {
        if (followTasks.containsKey(player)) {
            followTasks.get(player).task.cancel();
        }
        BukkitTask task = mob.getServer().getScheduler().runTaskTimer(LobbySecret.getInstance(), () -> {
            if (mob.isDead() || !player.isOnline() || !mob.getWorld().equals(player.getWorld())) {
                stop(player);
                return;
            }
            if (mob.hasLineOfSight(player)) {
                followTasks.get(player).timeOutOfSight = 0;
            } else {
                followTasks.get(player).timeOutOfSight++;
                if (followTasks.get(player).timeOutOfSight >= 5) {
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
        followTasks.put(player, new TimerData(mob, task));
    }

    public void stop(Player player) {
        if (followTasks.containsKey(player)) {
            followTasks.get(player).task.cancel();
            TimerData data = followTasks.remove(player);
            if (data != null && data.mob != null && !data.mob.isDead()) {
                data.mob.getPathfinder().stopPathfinding();
                data.mob.remove();
            }
        }
    }
}
