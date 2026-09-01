package com.wolfdrache.lobbysecret.manager;

import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.helper.MessageHelper;
import com.wolfdrache.lobbysecret.models.LobbySecretData;

import net.milkbowl.vault.economy.Economy;

public class CoinManager {

    private final Economy economy;

    public CoinManager(Economy economy) {
        this.economy = economy;
    }

    public void rewardPlayer(Player player, LobbySecretData secret) {
        if (economy != null) {
            economy.depositPlayer(player, secret.reward());
            MessageHelper.sendMessage(player, "§eDu hast das Lobby-Secret Nummer " + secret.number() + " §3" + secret.name() + " §egefunden.");
            MessageHelper.sendMessage(player, "§eBelohnung: §3" + secret.reward() + " Coins §eerhalten.");
        }
    }
}
