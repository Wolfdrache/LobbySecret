package com.wolfdrache.lobbysecret.General.teamMenu.teamui.builder;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.serverapi.gamemodes.roundManagement.PluginData;
import com.wolfdrache.serverapi.gamemodes.roundManagement.RoundService;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;

import java.util.List;

public class EditGui implements Listener {
    private final List<Integer> borderSlots = List.of(0, 1, 2, 3, 4, 5, 6, 7, 8,
            9, 17,
            18, 26,
            27, 28, 29, 30, 31, 32, 33, 34, 35);
    private final List<Integer> contentSlots = List.of(10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25);
    private static EditGui instance;

    private final RoundService roundService;

    public EditGui(RoundService roundService) {
        this.roundService = roundService;
        instance = this;
    }

    public static void open(Player player) {
        instance.open(player, 0);
    }

    private void open(Player player, int page) {
        Inventory gui = Bukkit.createInventory(null, 36, Helper.createComponent("§ePlugin Auswahl"));
        for (int slot : borderSlots) {
            gui.setItem(slot, ItemHelper.createFillerItem(Material.GRAY_STAINED_GLASS_PANE));
        }
        gui.setItem(27, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(35, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(31, NavItems.returnItem);
    }
}
