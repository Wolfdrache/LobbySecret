package com.wolfdrache.lobbysecret.General.listener;

import org.bukkit.GameMode;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import org.bukkit.event.hanging.HangingBreakEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.vehicle.VehicleDamageEvent;
import org.bukkit.event.vehicle.VehicleMoveEvent;

public class ProtectionListener implements Listener {

    @EventHandler
    public void onPlayerInteract(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof ItemFrame itemFrame)) return;
        if (!itemFrame.getWorld().getName().equalsIgnoreCase("world")) return;
        Player player = event.getPlayer();
        if (player.hasPermission("lobbysecret.hanging") && player.getGameMode() == GameMode.CREATIVE) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onHangingDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Hanging hanging)) return;
        if (!hanging.getWorld().getName().equalsIgnoreCase("world")) return;
        if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
            if (damageByEntityEvent.getDamager() instanceof Player player) {
                if (player.hasPermission("lobbysecret.hanging") && player.getGameMode() == GameMode.CREATIVE) return;
            }
        }
        event.setCancelled(true);
    }

    @EventHandler 
    public void onHangingBreak(HangingBreakEvent event) {
        Hanging hanging = event.getEntity();
        if (!hanging.getWorld().getName().equalsIgnoreCase("world")) return;
        if (event instanceof HangingBreakByEntityEvent damageByEntityEvent) {
            if (damageByEntityEvent.getRemover() instanceof Player player) {
                if (player.hasPermission("lobbysecret.hanging") && player.getGameMode() == GameMode.CREATIVE) return;
            }
        }
        event.setCancelled(true);
    }

    @EventHandler
    public void onBoatDamage(VehicleDamageEvent event) {
        if (!(event.getVehicle() instanceof Boat boat)) return;
        if (!boat.getWorld().getName().equalsIgnoreCase("world")) return;
        if (event.getAttacker() instanceof Player player) {
            if (player.hasPermission("lobbysecret.boat") && player.getGameMode() == GameMode.CREATIVE) return;
        }
        event.setCancelled(true);
    }

    @EventHandler 
    public void onLobbyBoatPush(VehicleMoveEvent event) {
        if (!(event.getVehicle() instanceof Boat boat)) return;
        if (!boat.getLocation().getBlock().getWorld().getName().equalsIgnoreCase("world")) return;

        if (boat.getPassengers().isEmpty()) {
            boat.teleport(event.getFrom());
            return;
        }
        if (!(boat.getPassengers().get(0) instanceof Player driver)) {
            boat.teleport(event.getFrom());
            return;
        }
        if (driver.getGameMode() == GameMode.CREATIVE && driver.hasPermission("lobbysecret.boat")) {
            return;
        }
        boat.teleport(event.getFrom());
        return;
    }

    @EventHandler
    public void onBoatInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (!(event.getRightClicked() instanceof Boat boat)) return;
        if (!boat.getLocation().getBlock().getWorld().getName().equalsIgnoreCase("world")) return;

        if (player.getGameMode() == GameMode.CREATIVE && player.hasPermission("lobbysecret.boat")) {
            return;
        }
        event.setCancelled(true);
    }
}
