package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.ProfileItems;
import com.wolfdrache.lobbysecret.LobbySecrets.SecretManager;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;
import com.wolfdrache.lobbysecret.LobbySecrets.models.PlayerSecret;

public class LobbySecretGui {

    private final SecretManager secretManager;

    private final int maxPages;

    public LobbySecretGui(SecretManager secretManager) {
        this.secretManager = secretManager;
        maxPages = LobbyInvHelper.calculateMaxPages(secretManager.secrets);
    }

    public Inventory open(Player player, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.SECRET, player);

        if (page > 0) {
            inventory.setItem(45, ProfileItems.PREVIOUS_ARROW);
        }
        if (page < maxPages) {
            inventory.setItem(53, ProfileItems.NEXT_ARROW);
        }

        PlayerSecret playerSecret = secretManager.playerSecrets.get(player);
        List<LobbySecretData> lobbySecrets;
        int firstSecret = page * LobbyInvHelper.freeSlots.size();
        int lastSecret = Math.min(firstSecret + LobbyInvHelper.freeSlots.size(), secretManager.secrets.size());
        lobbySecrets = secretManager.secrets.subList(firstSecret, lastSecret);
        for (int i = 0; i < lobbySecrets.size(); i++) {
            LobbySecretData secret = lobbySecrets.get(i);
            if (playerSecret.foundSecrets().contains(secret)) {
                inventory.setItem(LobbyInvHelper.freeSlots.get(i), ItemHelper.lobbySecretItem(secret));
            } else {
                inventory.setItem(LobbyInvHelper.freeSlots.get(i), ItemHelper.createHiddenSecret(secret));
            }
        }
        player.openInventory(inventory);
        return inventory;
    }
}
