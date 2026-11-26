package com.wolfdrache.lobbysecret.LobbySecrets.listener;

import com.wolfdrache.lobbysecret.General.achievements.AchievementHelper;
import org.bukkit.Bukkit;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

import com.wolfdrache.lobbysecret.LobbySecret;
import com.wolfdrache.lobbysecret.LobbySecrets.SecretManager;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.NpcHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;
import com.wolfdrache.lobbysecret.LobbySecrets.models.PlayerSecret;

public class LobbySecretListener implements Listener {
    private final SecretManager secretManager;
    private final LobbyGuiListener lobbyGuiListener;

    public LobbySecretListener(SecretManager secretManager, LobbyGuiListener lobbyGuiListener) {
        this.secretManager = secretManager;
        this.lobbyGuiListener = lobbyGuiListener;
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
                secretManager.savePlayerSecrets(player);
                AchievementHelper.UpdateAchievementProgress(player, 0, AchievementHelper.AchievementType.SECRETS);
            }
        }
    }
    
    @EventHandler 
    public void onArmorStandInteract(PlayerArmorStandManipulateEvent event) {
        ArmorStand armorStand = event.getRightClicked();
        if (!armorStand.getScoreboardTags().contains(NpcHelper.npcTag)) return;
        event.setCancelled(true);

        Bukkit.getScheduler().runTaskLater(LobbySecret.getInstance(), () -> lobbyGuiListener.openGui(LobbyInvHelper.LobbyInvType.SECRET, event.getPlayer(), 0), 1L);
    }
}
