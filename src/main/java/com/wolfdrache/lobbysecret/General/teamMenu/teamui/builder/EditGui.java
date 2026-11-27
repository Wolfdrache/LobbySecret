package com.wolfdrache.lobbysecret.General.teamMenu.teamui.builder;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.serverapi.gamemodes.roundManagement.PluginData;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EditGui implements Listener {
    private static class Data {
        public final int page;
        public final Map<Integer, PluginData> pluginSlotMap;
        public final Inventory gui;

        public Data(int page, Map<Integer, PluginData> pluginSlotMap, Inventory gui) {
            this.page = page;
            this.pluginSlotMap = pluginSlotMap;
            this.gui = gui;
        }
    }
    private final List<Integer> borderSlots = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 17,
            18, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35);
    private final List<Integer> contentSlots = List.of(10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25);
    private static EditGui instance;

    private final RoundService roundService;
    private final Map<Player, Data> playerDataMap = new HashMap<>();

    public EditGui(RoundService roundService) {
        this.roundService = roundService;
        instance = this;
    }

    public static void open(Player player) {
        instance.open(player, 0);
    }

    private void open(Player player, int page) {
        Inventory gui = Bukkit.createInventory(null, 36, Helper.createComponent("§6Plugin Auswahl"));
        for (int slot : borderSlots) {
            gui.setItem(slot, ItemHelper.createFillerItem(Material.GRAY_STAINED_GLASS_PANE));
        }
        List<PluginData> allPlugins = roundService.getAllPluginData().stream().filter(pluginData -> pluginData.getEditFunction() != null).toList();
        int startIndex = page * contentSlots.size();
        int endIndex = Math.min(startIndex + contentSlots.size(), allPlugins.size());
        List<PluginData> plugins = allPlugins.subList(startIndex, endIndex);
        Map<Integer, PluginData> pluginSlotMap = new HashMap<>();
        for (int i = 0; i < plugins.size(); i++) {
            PluginData pluginData = plugins.get(i);
            gui.setItem(contentSlots.get(i), Helper.hideAttributes(pluginData.getDisplayItem()));
            pluginSlotMap.put(contentSlots.get(i), pluginData);
        }
        gui.setItem(27, page > 0 ? NavItems.PREVIOUS_ARROW : ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(35, page < LobbyInvHelper.calculateMaxPages(allPlugins, contentSlots) ? NavItems.NEXT_ARROW : ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(31, NavItems.returnItem);
        player.openInventory(gui);
        playerDataMap.put(player, new Data(page, pluginSlotMap, gui));
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        if (!event.getView().getTopInventory().equals(data.gui)) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType().isAir()) return;
        if (clickedItem.equals(NavItems.returnItem)) {
            BuilderToolsGui.open(player);
        } else if (clickedItem.equals(NavItems.NEXT_ARROW)) {
            open(player, data.page + 1);
        } else if (clickedItem.equals(NavItems.PREVIOUS_ARROW)) {
            open(player, data.page - 1);
        }
        if (!event.getInventory().equals(data.gui)) return;
        int slot = event.getSlot();
        PluginData pluginData = data.pluginSlotMap.get(slot);
        if (pluginData != null && pluginData.getEditFunction() != null) {
            EditRoundSelectorGui.open(player, pluginData);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        if (!event.getInventory().equals(data.gui)) return;
        playerDataMap.remove(player);
    }
}
