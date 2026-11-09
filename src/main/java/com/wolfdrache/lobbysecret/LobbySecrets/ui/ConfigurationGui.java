package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;

public class ConfigurationGui {

    public Inventory open(Player player) {
        Inventory gui = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.CONFIGURATION, player);
        player.openInventory(gui);
        return gui;
    }
}
