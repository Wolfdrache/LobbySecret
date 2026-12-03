package com.wolfdrache.lobbysecret.General.teamMenu.teamui.builder;

import java.util.HashMap;
import java.util.Map;

import com.wolfdrache.aseAPI.ArmorstandEditorService;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuItems;
import com.wolfdrache.lobbysecret.General.teamMenu.teamui.TeamMenuGui;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.items.NavItems;

public class BuilderToolsGui implements Listener {
    private static BuilderToolsGui instance;
    private final ArmorstandEditorService aseService;

    public BuilderToolsGui(ArmorstandEditorService aseService) {
        instance = this;
        this.aseService = aseService;
    }

    public static void open(Player player) {
        instance.openGui(player);
    }

    private final Map<Player, Inventory> builderInventories = new HashMap<>();

    private void openGui(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, Helper.createComponent("§6Builder §8Tools"));
        gui.setItem(11, TeamMenuItems.editItem);
        gui.setItem(15, aseService.getArmorstandEditorItem());
        gui.setItem(22, NavItems.returnItem);
        builderInventories.put(player, gui);
        player.openInventory(gui);
    }

    @EventHandler 
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!builderInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(builderInventories.get(player))) return;
        event.setCancelled(true);
        org.bukkit.inventory.ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(NavItems.returnItem)) {
            TeamMenuGui.open(player);
        } else if (clickedItem.equals(TeamMenuItems.editItem)) {
            EditGui.open(player);
        } else if (clickedItem.isSimilar(aseService.getArmorstandEditorItem())) {
            aseService.givePlayerArmorstandEditorItem(player);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!builderInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(builderInventories.get(player))) return;
        builderInventories.remove(player);
    }
}
