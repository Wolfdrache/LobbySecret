package com.wolfdrache.lobbysecret.General.teamMenu.teamui;

import java.util.HashMap;
import java.util.Map;

import com.wolfdrache.lobbysecret.General.teamMenu.teamui.builder.BuilderToolsGui;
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
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuItems;

public class TeamMenuGui implements Listener {
    private static TeamMenuGui instance;
    private final Map<Player, Inventory> teamInventories = new HashMap<>();

    public TeamMenuGui() {
        instance = this;
    }

    public static void open(Player player) {
        instance.openPlayer(player);
    }

    private void openPlayer(Player player) {
        Inventory gui = Bukkit.createInventory(null, 27, Helper.createComponent("§6§lTeam§8§l-§e§lMenü"));
        gui.setItem(0, Helper.createNamedItem(Material.CYAN_STAINED_GLASS_PANE, "§3Konfigurationen"));
        gui.setItem(1, Helper.createNamedItem(Material.CYAN_STAINED_GLASS_PANE, "§3Konfigurationen"));
        gui.setItem(2, Helper.createNamedItem(Material.CYAN_STAINED_GLASS_PANE, "§3Konfigurationen"));
        gui.setItem(9, TeamMenuItems.onlineStatusItem);
        gui.setItem(3, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
        gui.setItem(12, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
        gui.setItem(21, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
        gui.setItem(7, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
        gui.setItem(16, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
        gui.setItem(25, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
        gui.setItem(4, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(6, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(8, Helper.createNamedItem(Material.YELLOW_STAINED_GLASS_PANE, "§4Admin-Bereich"));
        gui.setItem(13, ItemHelper.createTeamLeaderHead("321Productions", "§9Dev"));
        gui.setItem(14, ItemHelper.createTeamLeaderHead("4nd1x", "§eBuilder"));
        gui.setItem(15, ItemHelper.createTeamLeaderHead("Tino1132", "§2Mod§7/§aSup"));
        gui.setItem(5, ItemHelper.createTeamOnlineItem());

        gui.setItem(17, (player.hasPermission("team.admin")) ? TeamMenuItems.AdminTools : TeamMenuItems.notAllowed);
        gui.setItem(22, (player.hasPermission("team.dev")) ? TeamMenuItems.DevTools : TeamMenuItems.notAllowed);
        gui.setItem(23, (player.hasPermission("team.builder")) ? TeamMenuItems.BuilderTools : TeamMenuItems.notAllowed);
        gui.setItem(24, (player.hasPermission("team.sup") || player.hasPermission("team.mod")) ? TeamMenuItems.SupModTools : TeamMenuItems.notAllowed);
        gui.setItem(26, TeamMenuItems.notAllowed);

        teamInventories.put(player, gui);
        player.openInventory(gui);
    }

    @EventHandler 
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!teamInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(teamInventories.get(player))) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(TeamMenuItems.BuilderTools)) {
            BuilderToolsGui.open(player);
        } else if (clickedItem.equals(TeamMenuItems.DevTools)) {
            DevToolsGui.open(player);
        } else if (clickedItem.equals(TeamMenuItems.SupModTools)) {
            ModSupToolsGui.open(player);
        } else if (clickedItem.equals(TeamMenuItems.AdminTools)) {
            AdminToolsGui.open(player);
        } else if (clickedItem.equals(TeamMenuItems.onlineStatusItem)) {
            OnlineStatusGui.open(player);
        }
    }

    @EventHandler 
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!teamInventories.containsKey(player)) return;
        if (!event.getView().getTopInventory().equals(teamInventories.get(player))) return;
        teamInventories.remove(player);
    }
}
