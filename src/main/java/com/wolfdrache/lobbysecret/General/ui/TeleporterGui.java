package com.wolfdrache.lobbysecret.General.ui;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.lobbysecret.General.manager.LobbyManager;

public class TeleporterGui implements Listener {
    private final LobbyManager lobbyManager;

    private final Map<Player, Inventory> playerInventories = new HashMap<>();

    public TeleporterGui(LobbyManager lobbyManager) {
        this.lobbyManager = lobbyManager;
    }
    
    public void open(Player player) {
        Inventory inventory = Bukkit.createInventory(null, 45, MessageHelper.createComponent("§6Teleporter"));
        for (int i = 0; i < inventory.getSize(); i++) {
            inventory.setItem(i, ItemHelper.createFillerItem(Material.GRAY_STAINED_GLASS_PANE));
        }
        for (Map.Entry<Integer, ItemStack> entry : lobbyManager.getTeleporterItems().entrySet()) {
            inventory.setItem(entry.getKey(), entry.getValue());
        }
        playerInventories.put(player, inventory);
        player.openInventory(inventory);
    }

    @EventHandler 
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(playerInventories.get(player))) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (ItemHelper.isTeleporterItem(clickedItem)) {
            Location teleport = ItemHelper.getTeleport(clickedItem);
            if (teleport != null) {
                player.teleport(teleport);
                player.playSound(player.getLocation(), Sound.ENTITY_SHULKER_TELEPORT, 1.0f, 0.5f);
            }
        }
    }

    @EventHandler 
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (playerInventories.containsKey(player)) {
            if (event.getView().getTopInventory().equals(playerInventories.get(player))) {
                playerInventories.remove(player);
            }
        }
    }
}
