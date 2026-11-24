package com.wolfdrache.lobbysecret.General.manager;

import com.wolfdrache.serverapi.coins.CoinService;
import org.bukkit.entity.Player;

import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.models.LobbySecretData;

public class CoinManager {

    private static CoinService coinService;

    public CoinManager(CoinService coinService) {
        CoinManager.coinService = coinService;
    }

    public static CoinService getCoinService() {
        return coinService;
    }

    public void rewardPlayer(Player player, LobbySecretData secret) {
        if (coinService.giveCoins(player, secret.reward())) {
            MessageHelper.sendMessage(player, "§eDu hast das Lobby-Secret Nummer " + secret.number() + " §3" + secret.name() + " §egefunden.");
            MessageHelper.sendMessage(player, "§eBelohnung: §3" + secret.reward() + " Coins §eerhalten.");
        } else {
            MessageHelper.sendMessage(player, "§cFehler beim Hinzufügen der Coins. Bitte wende dich an einen Administrator.");
        }
    }

    public boolean spendCoins(Player player, int amount) {
        if (coinService.hasEnoughCoins(player, amount)) {
            return coinService.spentCoins(player, amount);
        }
        return false;
    }

    public int getCoins(Player player) {
        return coinService.getCoins(player);
    }
}
