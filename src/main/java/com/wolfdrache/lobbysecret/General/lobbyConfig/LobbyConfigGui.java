package com.wolfdrache.lobbysecret.General.lobbyConfig;

import java.util.HashMap;
import java.util.Map;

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

    private final Map<Player, Inventory> playerInventories = new HashMap<>();
    public LobbyConfigGui(LobbyConfigManager lobbyConfigManager) {
        this.lobbyConfigManager = lobbyConfigManager;
    }

    public void open(Player player) {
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

        gui.setItem(10, LobbyConfigItems.PLAYER_VISIBILITY_ITEM);
        gui.setItem(19, ItemHelper.createLobbyConfigItem(playerLobbyConfig.playerVisibility));

        gui.setItem(12, LobbyConfigItems.SCOREBOARD_VISIBILITY_ITEM);
        gui.setItem(21, ItemHelper.createLobbyConfigItem(playerLobbyConfig.scoreBoardVisibility));

        gui.setItem(14, LobbyConfigItems.NOT_IMPLEMENTED_ITEM);
        gui.setItem(23, LobbyConfigItems.NOT_IMPLEMENTED_MODE);

        gui.setItem(16, LobbyConfigItems.NOT_IMPLEMENTED_ITEM);
        gui.setItem(25, LobbyConfigItems.NOT_IMPLEMENTED_MODE);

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
        if (!ItemHelper.isLobbyConfigItem(clickedItem)) return;
        LobbyConfigType type = ItemHelper.getLobbyConfigType(clickedItem);
        if (type == null) return;
        lobbyConfigManager.rotatePlayerLobbyConfigType(player, type);
        open(player);
    }

    @EventHandler 
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!playerInventories.containsKey(player)) return;
        if (!playerInventories.get(player).equals(event.getInventory())) return;
        playerInventories.remove(player);
    }
}
