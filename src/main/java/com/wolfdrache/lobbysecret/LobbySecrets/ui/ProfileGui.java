package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.serverapi.gamemodes.GameService;

public class ProfileGui {

    private final GameService gameService;
    private final CoinManager coinManager;

    public ProfileGui(GameService gameService, CoinManager coinManager) {
        this.gameService = gameService;
        this.coinManager = coinManager;
    }

    private final List<Integer> statsSlots = new ArrayList<>(List.of(
        // 19, 20, 21, 22, 23, 24, 25,
        //             28, 29, 30, 31, 32, 33, 34,
                    37, 38, 39, 40, 41, 42, 43)
    );

    public Inventory open(Player player, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.PROFILE, player);
        List<ItemStack> items = gameService.getStatsItems(player);

        int coins = coinManager.getCoins(player);
        inventory.setItem(21, ItemHelper.createCoinItem(player, coins));
        inventory.setItem(23, ItemHelper.createPlayTimeItem(player));
        inventory.setItem(45, NavItems.PREVIOUS_ARROW);
        inventory.setItem(53, NavItems.NEXT_ARROW);

        inventory.setItem(28, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        inventory.setItem(29, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        inventory.setItem(30, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        inventory.setItem(31, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        inventory.setItem(32, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        inventory.setItem(33, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        inventory.setItem(34, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));

        if (!items.isEmpty()) {
            int normalizedPage = Math.floorMod(page, items.size());
            for (int i = 0; i < statsSlots.size(); i++) {
                int statsIndex = Math.floorMod(i + normalizedPage, items.size());
                inventory.setItem(statsSlots.get(i), items.get(statsIndex));
            }
        }

        player.openInventory(inventory);
        return inventory;
    }
}
