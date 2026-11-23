package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.ProfileItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.serverapi.configuration.ConfigurationService;
import com.wolfdrache.serverapi.configuration.ConfigurationService.Status;

public class ConfigurationGui {
    private final ConfigurationService configurationService;
    public ConfigurationGui(ConfigurationService configurationService) {
        this.configurationService = configurationService;
    }

    public Inventory open(Player player) {
        Status msgMode = configurationService.getMsgStatus(player);
        Status friendRequestMode = configurationService.getFriendRequestStatus(player);
        Status partyMode = configurationService.getPartyInviteStatus(player);
        Inventory gui = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.CONFIGURATION, player);
        gui.setItem(20, ProfileItems.MSG_CONFIGURATION_ITEM);
        gui.setItem(29, ItemHelper.createConfigurationIcon(msgMode.getMaterial(), msgMode.getDisplayName(), ConfigurationService.ConfigurationKey.MSG));
        gui.setItem(22, ProfileItems.FRIEND_REQUEST_CONFIGURATION_ITEM);
        gui.setItem(31, ItemHelper.createConfigurationIcon(friendRequestMode.getMaterial(), friendRequestMode.getDisplayName(), ConfigurationService.ConfigurationKey.FRIEND));
        gui.setItem(24, ProfileItems.PARTY_CONFIGURATION_ITEM);
        gui.setItem(33, ItemHelper.createConfigurationIcon(partyMode.getMaterial(), partyMode.getDisplayName(), ConfigurationService.ConfigurationKey.PARTY));
        player.openInventory(gui);
        return gui;
    }

    public void handleConfigurationClick(Player player, ItemStack clickedItem, boolean forward) {
        ConfigurationService.ConfigurationKey key = ItemHelper.getConfigurationKey(clickedItem);
        if (key != null) {
            configurationService.rotateStatus(player, key, forward);
        }
    }
}
