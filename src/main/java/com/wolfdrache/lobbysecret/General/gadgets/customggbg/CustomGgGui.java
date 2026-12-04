package com.wolfdrache.lobbysecret.General.gadgets.customggbg;

import com.wolfdrache.lobbysecret.General.gadgets.GadgetItems;
import com.wolfdrache.lobbysecret.General.gadgets.helper.GadgetsGuiHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class CustomGgGui {
    private final CustomGgManager ggManager;

    public CustomGgGui(CustomGgManager ggManager) {
        this.ggManager = ggManager;
    }

    public Inventory open(Player player, int page, boolean isGg) {
        List<ItemStack> allOptions = ggManager.ggService.getAvailableOptionsItems(player, isGg);
        Inventory gui = GadgetsGuiHelper.createBaseInventory(isGg? GadgetsGuiHelper.Gadgets.GG : GadgetsGuiHelper.Gadgets.BG);
        if (page > 0) {
            gui.setItem(2, NavItems.PREVIOUS_ARROW);
        }
        if (page < LobbyInvHelper.calculateMaxPages(allOptions, GadgetsGuiHelper.freeSlots)) {
            gui.setItem(8, NavItems.NEXT_ARROW);
        }
        if (ggManager.ggService.hasOwnOptionPermission(player)) {
            gui.setItem(5, GadgetItems.ownGgBgItem);
        }
        int firstOption = page * GadgetsGuiHelper.freeSlots.size();
        int lastOption = Math.min(firstOption + GadgetsGuiHelper.freeSlots.size(), allOptions.size());
        List<ItemStack> optionsToDisplay = allOptions.subList(firstOption, lastOption);
        for (int i = 0; i < optionsToDisplay.size(); i++) {
            gui.setItem(GadgetsGuiHelper.freeSlots.get(i), optionsToDisplay.get(i));
        }
        player.openInventory(gui);
        return gui;
    }
}
