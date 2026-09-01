package com.wolfdrache.lobbysecret.LobbySecrets;

import org.bukkit.Bukkit;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;
import com.wolfdrache.lobbysecret.LobbySecrets.models.PlayerSecret;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.LobbySecretGui;

public class LobbySecretListener implements Listener {
    private final SecretManager secretManager;
    private final LobbySecretGui lobbySecretGui;
    private final LobbySecret plugin;

    public LobbySecretListener(SecretManager secretManager, LobbySecretGui lobbySecretGui, LobbySecret plugin) {
        this.secretManager = secretManager;
        this.lobbySecretGui = lobbySecretGui;
        this.plugin = plugin;
    }

    @EventHandler 
    public void onPlayerJoin(PlayerJoinEvent event) {
        secretManager.loadPlayerSecrets(event.getPlayer());
    }

    @EventHandler 
    public void onPlayerQuit(PlayerQuitEvent event) {
        secretManager.savePlayerSecrets(event.getPlayer());
        secretManager.playerSecrets.remove(event.getPlayer());
    }

    @EventHandler 
    public void secretDetection(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!player.getWorld().equals(secretManager.world)) return;
        PlayerSecret playerSecret = secretManager.playerSecrets.get(player);
        for (LobbySecretData secret : secretManager.secrets) {
            if (playerSecret.foundSecrets().contains(secret)) continue;
            double distance = player.getLocation().distance(secret.location());
            if (distance <= secret.radius()) {
                secretManager.playerFoundSecret(player, secret);
            }
        }
    }
    
    @EventHandler 
    public void onArmorStandInteract(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof ArmorStand armorStand)) return;
        if (!armorStand.getScoreboardTags().contains(NpcHelper.npcTag)) return;
        event.setCancelled(true);

        Bukkit.getScheduler().runTaskLater(plugin, () -> lobbySecretGui.open(event.getPlayer(), 0), 1L);
    }
}
