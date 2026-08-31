package com.wolfdrache.lobbysecret.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import com.wolfdrache.lobbysecret.manager.SecretManager;

public class ConnectionListener implements Listener {
    private final SecretManager secretManager;

    public ConnectionListener(SecretManager secretManager) {
        this.secretManager = secretManager;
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
}
