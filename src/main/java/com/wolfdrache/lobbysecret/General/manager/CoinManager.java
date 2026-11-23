package com.wolfdrache.lobbysecret.General.manager;

import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;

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

    public void removeCoins(Player player, int amount) {
        if (economy != null) {
            economy.withdrawPlayer(player, amount);
        }
    }

    public int getCoins(Player player) {
        if (economy != null) {
            return (int) economy.getBalance(player);
        }
        return 0;
    }
}
