package com.wolfdrache.lobbysecret.manager;

import org.bukkit.entity.Player;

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
            player.sendMessage("Du hast das Lobby-Secret " + secret.name() + " gefunden und " + secret.reward() + " Münzen erhalten!");
        }
    }
}
