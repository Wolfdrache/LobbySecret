package com.wolfdrache.lobbysecret.General.teamMenu.teamui;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuItems;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;

public class OnlineStatusGui implements Listener {
    private static OnlineStatusGui instance;

    private final TeamMenuManager teamMenuManager;
    private final Map<Player, Inventory> playerInventories = new HashMap<>();

    public OnlineStatusGui(TeamMenuManager teamMenuManager) {
        this.teamMenuManager = teamMenuManager;
        instance = this;
    }

    public static void open(Player player) {
        instance.openPlayer(player);
    }

    private void openPlayer(Player player) {
        TeamMenuManager.TeamMemberConfig config = teamMenuManager.getConfig(player);
        Inventory gui = Bukkit.createInventory(null, 27, Helper.createComponent("§3Online Status Updates"));
        gui.setItem(0, Helper.createNamedItem(Material.LIME_GLAZED_TERRACOTTA, "§aSupporter"));
        gui.setItem(9, TeamMenuItems.createJoinMessageVisibilityItem(config.sup, TeamMenuItems.RankKey.Sup));
        gui.setItem(2, Helper.createNamedItem(Material.GREEN_GLAZED_TERRACOTTA, "§2Moderatoren"));
        gui.setItem(11, TeamMenuItems.createJoinMessageVisibilityItem(config.mod, TeamMenuItems.RankKey.Mod));
        gui.setItem(4, Helper.createNamedItem(Material.RED_GLAZED_TERRACOTTA, "§4Administratoren"));
        gui.setItem(13, TeamMenuItems.createJoinMessageVisibilityItem(config.admin, TeamMenuItems.RankKey.Admin));
        gui.setItem(6, Helper.createNamedItem(Material.BLUE_GLAZED_TERRACOTTA, "§9Developer"));
        gui.setItem(15, TeamMenuItems.createJoinMessageVisibilityItem(config.dev, TeamMenuItems.RankKey.Dev));
        gui.setItem(8, Helper.createNamedItem(Material.YELLOW_GLAZED_TERRACOTTA, "§eBuilder"));
        gui.setItem(17, TeamMenuItems.createJoinMessageVisibilityItem(config.builder, TeamMenuItems.RankKey.Builder));
        gui.setItem(22, NavItems.returnItem);
        playerInventories.put(player, gui);
        player.openInventory(gui);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerInventories.containsKey(player)) return;
        Inventory inventory = playerInventories.get(player);
        if (!event.getView().getTopInventory().equals(inventory)) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType().isAir()) return;
        if (clickedItem.equals(NavItems.returnItem)) {
            TeamMenuGui.open(player);
        } else if (TeamMenuItems.isJoinMessageVisibilityItem(clickedItem)) {
            TeamMenuItems.RankKey rankKey = TeamMenuItems.getRankKeyFromItem(clickedItem);
            if (rankKey != null) {
                teamMenuManager.toggleJoinMessageVisibility(player, rankKey);
                openPlayer(player);
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!playerInventories.containsKey(player)) return;
        Inventory inventory = playerInventories.get(player);
        if (!event.getInventory().equals(inventory)) return;
        playerInventories.remove(player);
    }
}
