package com.wolfdrache.lobbysecret.listener;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.helper.NpcHelper;
import com.wolfdrache.lobbysecret.ui.LobbySecretGui;

public class InteractionListener implements Listener {
    private final LobbySecretGui lobbySecretGui;
    private final LobbySecret plugin;

    public InteractionListener(LobbySecretGui lobbySecretGui, LobbySecret plugin) {
        this.lobbySecretGui = lobbySecretGui;
        this.plugin = plugin;

    }

    @EventHandler 
    public void onArmorStandInteract(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof ArmorStand armorStand)) return;
        if (!armorStand.getScoreboardTags().contains(NpcHelper.npcTag)) return;
        event.setCancelled(true);

        Bukkit.getScheduler().runTaskLater(plugin, () -> lobbySecretGui.open(event.getPlayer(), 0), 1L);
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof ItemFrame itemFrame)) return;
        if (!itemFrame.getWorld().getName().equals("world")) return;
        Player player = event.getPlayer();
        if (player.hasPermission("lobbysecret.hanging") && player.getGameMode() == GameMode.CREATIVE) return;
        event.setCancelled(true);
    }

    @EventHandler 
    public void onHangingDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Hanging hanging)) return;
        if (!hanging.getWorld().getName().equals("world")) return;
        if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
            if (damageByEntityEvent.getDamager() instanceof Player player) {
                if (player.hasPermission("lobbysecret.hanging") && player.getGameMode() == GameMode.CREATIVE) return;
            }
        }
        event.setCancelled(true);
    }
}
