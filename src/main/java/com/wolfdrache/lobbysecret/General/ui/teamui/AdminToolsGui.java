package com.wolfdrache.lobbysecret.General.ui.teamui;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.items.TeamMenuItems;
import com.wolfdrache.lobbysecret.General.manager.LobbyManager;

public class AdminToolsGui implements Listener {
    private static AdminToolsGui instance;
    private final LobbyManager lobbyManager;

    public AdminToolsGui(LobbyManager lobbyManager) {
        instance = this;
        this.lobbyManager = lobbyManager;
    }

    public static void open(Player player) {
        instance.openGui(player);
    }

    private final Map<Player, Inventory> adminInventories = new HashMap<>();

    private void openGui(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, MessageHelper.createComponent("§2Admin §8Tools"));
        gui.setItem(11, TeamMenuItems.lobbyBuildItem);
        gui.setItem(22, NavItems.returnItem);
        adminInventories.put(player, gui);
        player.openInventory(gui);
    }

    @EventHandler 
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!adminInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(adminInventories.get(player))) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(NavItems.returnItem)) {
            TeamMenuGui.open(player);
        } else if (clickedItem.equals(TeamMenuItems.lobbyBuildItem)) {
            lobbyManager.toggleBuildMode(player);
            player.closeInventory();
            return;
        }
    }
}
