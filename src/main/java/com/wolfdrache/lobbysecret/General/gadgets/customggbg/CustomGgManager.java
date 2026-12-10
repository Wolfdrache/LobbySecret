package com.wolfdrache.lobbysecret.General.gadgets.customggbg;

import com.wolfdrache.customggbg.api.CustomGgService;
import com.wolfdrache.lobbysecret.General.manager.CoinManager;
import com.wolfdrache.serverapi.ApiService;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CustomGgManager {
    final CustomGgService ggService;
    private final CoinManager coinManager;

    public CustomGgManager(CustomGgService ggService, CoinManager coinManager) {
        this.ggService = ggService;
        this.coinManager = coinManager;
    }

    public String getOptionFromItem(ItemStack item) {
        return ggService.getOptionFromItem(item);
    }

    public boolean isOptionAvailable(Player player, String option, boolean isGg) {
        return ggService.isOptionAvailable(player, option, isGg);
    }

    public void updateFavorite(Player player, String option, boolean isGg) {
        ggService.updateFavorites(player, option, isGg);
    }

    public void selectOption(Player player, String option, boolean isGg) {
        String currentReplacement = ggService.getReplacement(player, isGg);
        if (currentReplacement != null && currentReplacement.equals(option)) {
            ggService.setReplacement(player, null, isGg);
        } else {
            ggService.setReplacement(player, option, isGg);
        }
    }

    public void buyOption(Player player, String option, boolean isGg) {
        int price = ggService.getPriceForOption(option, isGg);
        if (ApiService.getCoinService().hasEnoughCoins(player, price)) {
            coinManager.spendCoins(player, price);
            ggService.addBoughtOption(player, option, isGg);
        }
    }

    public void openOwnOptionsGui(Player player, boolean isGg) {
        ggService.openOwnOptionsGui(player, isGg);
    }
}
