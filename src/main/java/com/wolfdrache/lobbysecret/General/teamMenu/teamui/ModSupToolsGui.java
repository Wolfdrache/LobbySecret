package com.wolfdrache.lobbysecret.General.teamMenu.teamui;

import com.wolfdrache.serverapi.ApiService;
import com.wolfdrache.serverapi.reports.OpenReportsGuiEvent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuItems;
import com.wolfdrache.serverapi.reports.ReportService;

import java.util.HashMap;
import java.util.Map;

public class ModSupToolsGui implements Listener {
    private static ModSupToolsGui instance;
    private final ReportService reportService;

    public ModSupToolsGui() {
        instance = this;
        this.reportService = ApiService.getReportService();
    }

    public static void open(Player player) {
        instance.openGui(player);
    }

    private final Map<Player, Inventory> modSupInventories = new HashMap<>();
    private final Map<Player, Inventory> reportsGuiInventories = new HashMap<>();

    private void openGui(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, Helper.createComponent("§2Mod §aSupport §8Tools"));
        gui.setItem(11, TeamMenuItems.reportsItem);
        gui.setItem(22, NavItems.returnItem);
        modSupInventories.put(player, gui);
        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!modSupInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(modSupInventories.get(player))) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(NavItems.returnItem)) {
            TeamMenuGui.open(player);
        } else if (clickedItem.equals(TeamMenuItems.reportsItem)) {
            reportService.openReportsGui(player);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!modSupInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(modSupInventories.get(player))) return;
        modSupInventories.remove(player);
    }

    @EventHandler
    public void onReportsGuiOpen(OpenReportsGuiEvent event) {
        Player player = event.getPlayer();
        Inventory reportsGui = event.getInventory();
        reportsGui.setItem(reportsGui.getSize() - 5, NavItems.returnItem);
        reportsGuiInventories.put(player, reportsGui);
    }

    @EventHandler
    public void onReportsGuiReturnClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!reportsGuiInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(reportsGuiInventories.get(player))) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(NavItems.returnItem)) {
            ModSupToolsGui.open(player);
        }
    }

    @EventHandler
    public void onReportsGuiClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!reportsGuiInventories.containsKey(player)) return;
        if (!event.getInventory().equals(reportsGuiInventories.get(player))) return;
        reportsGuiInventories.remove(player);
    }
}
