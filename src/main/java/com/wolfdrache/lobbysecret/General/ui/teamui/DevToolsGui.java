package com.wolfdrache.lobbysecret.General.ui.teamui;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;

public class DevToolsGui implements Listener {
    private static DevToolsGui instance;

    public DevToolsGui() {
        instance = this;
    }

    public static void open(Player player) {
        instance.openGui(player);
    }

    private final Map<Player, Inventory> devInventories = new HashMap<>();

    private void openGui(Player player) {
        Inventory gui = org.bukkit.Bukkit.createInventory(null, 27, MessageHelper.createComponent("§9Dev §8Tools"));
        gui.setItem(22, NavItems.returnItem);
        devInventories.put(player, gui);
        player.openInventory(gui);
    }

    @EventHandler 
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!devInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(devInventories.get(player))) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(NavItems.returnItem)) {
            TeamMenuGui.open(player);
        }
    }

    @EventHandler 
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!devInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(devInventories.get(player))) return;
        devInventories.remove(player);
    }
}
