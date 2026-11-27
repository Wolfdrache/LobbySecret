package com.wolfdrache.lobbysecret.General.lobbyConfig;

import java.util.HashMap;
import java.util.Map;

import com.wolfdrache.serverapi.configuration.ConfigurationService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.lobbyConfig.LobbyConfigItems.LobbyConfigType;

public class LobbyConfigGui implements Listener {
    private final LobbyConfigManager lobbyConfigManager;
    private final ConfigurationService configurationService;

    private final Map<Player, Inventory> playerInventories = new HashMap<>();
    public LobbyConfigGui(LobbyConfigManager lobbyConfigManager, ConfigurationService configurationService) {
        this.lobbyConfigManager = lobbyConfigManager;
        this.configurationService = configurationService;
    }

    public void open(Player player) {
        ConfigurationService.Status friendOnlineStatus = configurationService.getFriendOnlineStatus(player);
        PlayerLobbyConfig playerLobbyConfig = lobbyConfigManager.getPlayerLobbyConfig(player);
        Inventory gui = Bukkit.createInventory(null, 36, Helper.createComponent("§3§lLobby§7§l-§b§lEinstellungen"));
        for (int i = 0; i < 9; i++)
            gui.setItem(i, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
        for (int i = 27; i < 36; i++)
            gui.setItem(i, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
        gui.setItem(9, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(18, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(17, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(26, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));

        gui.setItem(11, LobbyConfigItems.PLAYER_VISIBILITY_ITEM);
        gui.setItem(20, ItemHelper.createLobbyConfigItem(playerLobbyConfig.playerVisibility));

        gui.setItem(13, LobbyConfigItems.SCOREBOARD_VISIBILITY_ITEM);
        gui.setItem(22, ItemHelper.createLobbyConfigItem(playerLobbyConfig.scoreBoardVisibility));

        gui.setItem(15, LobbyConfigItems.FRIENDS_ONLINE_STATUS_CONFIGURATION_ITEM);
        gui.setItem(24, ItemHelper.createConfigurationIcon(friendOnlineStatus.getMaterial(), friendOnlineStatus.getDisplayName(), ConfigurationService.ConfigurationKey.FRIEND_ONLINE_STATUS));

        playerInventories.put(player, gui);
        player.openInventory(gui);
    }

    @EventHandler 
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(playerInventories.get(player))) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        if (ItemHelper.isLobbyConfigItem(clickedItem)) {
            LobbyConfigType type = ItemHelper.getLobbyConfigType(clickedItem);
            if (type == null) return;
            lobbyConfigManager.rotatePlayerLobbyConfigType(player, type, event.isLeftClick());
            open(player);
        } else if (ItemHelper.isConfigurationItem(clickedItem)) {
            ConfigurationService.ConfigurationKey key = ItemHelper.getConfigurationKey(clickedItem);
            if (key != null) {
                lobbyConfigManager.rotatePlayerApiConfigType(player, key, event.isLeftClick());
                open(player);
            }
        }
    }

    @EventHandler 
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!playerInventories.containsKey(player)) return;
        if (!playerInventories.get(player).equals(event.getInventory())) return;
        playerInventories.remove(player);
    }
}
