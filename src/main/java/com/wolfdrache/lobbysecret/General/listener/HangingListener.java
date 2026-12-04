package com.wolfdrache.lobbysecret.General.listener;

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

import com.wolfdrache.lobbysecret.General.manager.LobbyManager;

public class HangingListener implements Listener {
    private final LobbyManager lobbyManager;

    public HangingListener(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof ItemFrame itemFrame)) return;
        if (lobbyManager.isOutOfLobby(itemFrame.getLocation())) return;
        Player player = event.getPlayer();
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }

    @EventHandler
    public void onHangingDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Hanging hanging)) return;
        if (lobbyManager.isOutOfLobby(hanging.getLocation())) return;
        if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
            if (damageByEntityEvent.getDamager() instanceof Player player) {
                if (lobbyManager.isInBuildMode(player)) return;
            }
        }
        event.setCancelled(true);
    }

    @EventHandler 
    public void onHangingBreak(HangingBreakEvent event) {
        Hanging hanging = event.getEntity();
        if (lobbyManager.isOutOfLobby(hanging.getLocation())) return;
        if (event instanceof HangingBreakByEntityEvent damageByEntityEvent) {
            if (damageByEntityEvent.getRemover() instanceof Player player) {
                if (lobbyManager.isInBuildMode(player)) return;
            }
        }
        event.setCancelled(true);
    }

    @EventHandler
    public void onBoatDamage(VehicleDamageEvent event) {
        if (!(event.getVehicle() instanceof Boat boat)) return;
        if (lobbyManager.isOutOfLobby(boat.getLocation())) return;
        if (event.getAttacker() instanceof Player player) {
            if (lobbyManager.isInBuildMode(player)) return;
        }
        event.setCancelled(true);
    }

    @EventHandler 
    public void onLobbyBoatPush(VehicleMoveEvent event) {
        if (!(event.getVehicle() instanceof Boat boat)) return;
        if (lobbyManager.isOutOfLobby(boat.getLocation())) return;

        if (boat.getPassengers().isEmpty()) {
            boat.teleport(event.getFrom());
            return;
        }
        if (!(boat.getPassengers().getFirst() instanceof Player driver)) {
            boat.teleport(event.getFrom());
            return;
        }
        if (lobbyManager.isInBuildMode(driver)) return;
        boat.teleport(event.getFrom());
    }

    @EventHandler
    public void onBoatInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (!(event.getRightClicked() instanceof Boat boat)) return;
        if (lobbyManager.isOutOfLobby(boat.getLocation())) return;
        if (lobbyManager.isInBuildMode(player)) return;
        event.setCancelled(true);
    }
}
