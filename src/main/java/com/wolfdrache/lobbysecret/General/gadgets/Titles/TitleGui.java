package com.wolfdrache.lobbysecret.General.gadgets.Titles;

import com.wolfdrache.lobbysecret.General.gadgets.helper.GadgetsGuiHelper;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TitleGui {
    private record TitleSlots(Map<Integer, LobbyTitle> slotToTitleMap) {
    }
    private final TitleManager titleManager;

    private final Map<Player, TitleSlots> playerTitleSlotsMap = new HashMap<>();
    public TitleGui(TitleManager titleManager) {
        this.titleManager = titleManager;
    }

    public Inventory open(Player player, int page) {
        Inventory gui = GadgetsGuiHelper.createBaseInventory(GadgetsGuiHelper.Gadgets.Titles);

        int firstTitle = page * GadgetsGuiHelper.freeSlots.size();
        int lastTitle = Math.min(firstTitle + GadgetsGuiHelper.freeSlots.size(), titleManager.getAvailableTitles().size());
        List<LobbyTitle> titles = titleManager.getAvailableTitles().subList(firstTitle, lastTitle);
        if (page > 0) {
            gui.setItem(2, NavItems.PREVIOUS_ARROW);
        }
        if (page < LobbyInvHelper.calculateMaxPages(titleManager.getAvailableTitles(), GadgetsGuiHelper.freeSlots)) {
            gui.setItem(8, NavItems.NEXT_ARROW);
        }
        Map<Integer, LobbyTitle> slotToTitleMap = new HashMap<>();
        for (int i = 0; i < titles.size(); i++) {
            LobbyTitle title = titles.get(i);
            gui.setItem(GadgetsGuiHelper.freeSlots.get(i), ItemHelper.createTitleItem(title, titleManager.getPlayerTitles(player), player));
            slotToTitleMap.put(GadgetsGuiHelper.freeSlots.get(i), title);
        }
        playerTitleSlotsMap.put(player, new TitleSlots(slotToTitleMap));
        player.openInventory(gui);
        return gui;
    }

    public LobbyTitle getTitleForSlot(Player player, int slot) {
        TitleSlots titleSlots = playerTitleSlotsMap.get(player);
        if (titleSlots != null) {
            return titleSlots.slotToTitleMap.get(slot);
        }
        return null;
    }
}
