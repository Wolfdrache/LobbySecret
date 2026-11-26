package com.wolfdrache.lobbysecret.MinecartRoad;

import com.wolfdrache.lobbysecret.General.achievements.AchievementHelper;
import com.wolfdrache.lobbysecret.LobbySecret;
import org.bukkit.Bukkit;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;
import org.bukkit.util.Vector;
import org.spigotmc.event.entity.EntityDismountEvent;

public class RoadListener implements Listener {
    private final RoadManager roadManager;

    public RoadListener(RoadManager roadManager) {
        this.roadManager = roadManager;
    }
    
    @EventHandler 
    public void onRoadButton(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Block block = event.getClickedBlock();
        if (!(Tag.BUTTONS.isTagged(block.getType()))) return;
        RoadModel road = roadManager.getRoad(block.getLocation());
        if (road == null) return;
        roadManager.startRide(road, player);
    }

    @EventHandler
    public void onRideMonitor(VehicleMoveEvent event) {
        if (!(event.getVehicle() instanceof Minecart minecart)) return;
        if (!event.getVehicle().getScoreboardTags().contains(roadManager.ROAD_MINECART_TAG)) return;
        Player player = (Player) minecart.getPassengers().get(0);
        RoadModel road = roadManager.activeRides.get(player);
        
        Vector vector = minecart.getVelocity();
        if (vector.lengthSquared() > 0) {
            vector.normalize().multiply(0.6);
            minecart.setVelocity(vector);
        }

        if (road.end().distance(minecart.getLocation()) < 0.05) {
            roadManager.activeRides.remove(player);
            minecart.removePassenger(player);
            AchievementHelper.UpdateAchievementProgress(player, 1, AchievementHelper.AchievementType.TRAIN);
            return;
        } else if (road.wrongWay().distance(minecart.getLocation()) < 0.05) {
            roadManager.activeRides.remove(player);
            minecart.removePassenger(player);
            return;
        }
    }

    @EventHandler 
    public void onRideCancel(EntityDismountEvent event) {
        if (!(event.getDismounted() instanceof Minecart minecart)) return;
        if (!minecart.getScoreboardTags().contains(roadManager.ROAD_MINECART_TAG)) return;
        Player player = (Player) event.getEntity();
        roadManager.activeRides.remove(player);
        minecart.removePassenger(player);
        Bukkit.getScheduler().runTaskLater(LobbySecret.getInstance(), minecart::remove, 1L);
    }
}
