package com.wolfdrache.lobbysecret.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import com.wolfdrache.lobbysecret.manager.SecretManager;
import com.wolfdrache.lobbysecret.models.LobbySecretData;
import com.wolfdrache.lobbysecret.models.PlayerSecret;

public class LobbySecretListener implements Listener {
    private final SecretManager secretManager;

    public LobbySecretListener(SecretManager secretManager) {
        this.secretManager = secretManager;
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
}
