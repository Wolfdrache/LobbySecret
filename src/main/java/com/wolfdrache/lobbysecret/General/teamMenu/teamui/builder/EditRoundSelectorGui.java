package com.wolfdrache.lobbysecret.General.teamMenu.teamui.builder;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.teamMenu.TeamMenuItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.serverapi.gamemodes.roundManagement.IRound;
import com.wolfdrache.serverapi.gamemodes.roundManagement.PluginData;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundStatusUpdateEvent;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class EditRoundSelectorGui implements Listener {
    private static class Data {
        public final int page;
        public final PluginData pluginData;
        public final Map<Integer, IRound> roundToSlotMap;
        public final Inventory gui;

        public Data(int page, PluginData pluginData, Map<Integer, IRound> roundToSlotMap, Inventory gui) {
            this.page = page;
            this.pluginData = pluginData;
            this.roundToSlotMap = roundToSlotMap;
            this.gui = gui;
        }
    }
    private final List<Integer> borderSlots = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 17,
            18, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35);
    private final List<Integer> contentSlots = List.of(10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25);

    private static EditRoundSelectorGui instance;
    private final RoundService roundService;

    private final Map<Player, Data> playerDataMap = new HashMap<>();

    public static void open(Player player, PluginData pluginData) {
        instance.openGui(player, 0, pluginData);
    }

    public EditRoundSelectorGui(RoundService roundService) {
        instance = this;
        this.roundService = roundService;
    }

    private void openGui(Player player, int page, PluginData pluginData) {
        Inventory gui = Bukkit.createInventory(null, 36, Helper.createComponent("§6Map Auswahl"));
        for (int slot : borderSlots) {
            gui.setItem(slot, ItemHelper.createFillerItem(Material.GRAY_STAINED_GLASS_PANE));
        }
        List<IRound> allRounds = pluginData.getRounds();
        int startIndex = page * contentSlots.size();
        int endIndex = Math.min(startIndex + contentSlots.size(), allRounds.size());
        List<IRound> rounds = allRounds.subList(startIndex, endIndex);
        Map<Integer, IRound> roundToSlotMap = new HashMap<>();
        for (int i = 0; i < rounds.size(); i++) {
            IRound round = rounds.get(i);
            int slot = contentSlots.get(i);
            gui.setItem(slot, TeamMenuItems.createRoundItem(roundService.getRoundDataForRound(round)));
            roundToSlotMap.put(slot, round);
        }
        gui.setItem(27, page > 0 ? NavItems.PREVIOUS_ARROW : ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(35, page < LobbyInvHelper.calculateMaxPages(allRounds, contentSlots) ? NavItems.NEXT_ARROW : ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(31, NavItems.returnItem);
        player.openInventory(gui);
        playerDataMap.put(player, new Data(page, pluginData, roundToSlotMap, gui));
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
            EditGui.open(player);
        } else if (clickedItem.equals(NavItems.PREVIOUS_ARROW)) {
            openGui(player, data.page - 1, data.pluginData);
        } else if (clickedItem.equals(NavItems.NEXT_ARROW)) {
            openGui(player, data.page + 1, data.pluginData);
        }
        if (!event.getInventory().equals(data.gui)) return;
        int slot = event.getSlot();
        IRound round = data.roundToSlotMap.get(slot);
        if (round != null) {
            if (event.isLeftClick()) {
                roundService.executeEditFunction(player, round);
            } else if (event.isRightClick()) {
                roundService.executeSaveFunction(round);
                openGui(player, data.page, data.pluginData);
            }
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

    @EventHandler
    public void onRoundUpdate(RoundStatusUpdateEvent event) {
        Plugin plugin = event.getPlugin();
        PluginData pluginData = roundService.getPluginDataForPlugin(plugin);
        if (pluginData == null) return;
        for (Player player : new HashSet<>(playerDataMap.keySet())) {
            Data data = playerDataMap.get(player);
            if (data.pluginData.equals(pluginData)) {
                openGui(player, data.page, pluginData);
            }
        }
    }
}
