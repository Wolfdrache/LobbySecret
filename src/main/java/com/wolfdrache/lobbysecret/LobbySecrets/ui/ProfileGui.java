package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.LobbySecrets.ProfileItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.serverapi.gamemodes.GameService;

public class ProfileGui {

    private final GameService gameService;

    public ProfileGui(GameService gameService) {
        this.gameService = gameService;
    }

    public Inventory open(Player player, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.PROFILE, player);
        List<ItemStack> items = gameService.getStatsItems(player);
        if (page > 0) {
            inventory.setItem(45, NavItems.PREVIOUS_ARROW);
        }
        if (page < LobbyInvHelper.calculateMaxPages(items)) {
            inventory.setItem(53, NavItems.NEXT_ARROW);
        }

        int firstMember = page * LobbyInvHelper.freeSlots.size();
        int lastMember = Math.min(firstMember + LobbyInvHelper.freeSlots.size(), items.size());
        items = items.subList(firstMember, lastMember);
        for (int i = 0; i < items.size(); i++) {
            ItemStack item = items.get(i);
            int slot = LobbyInvHelper.freeSlots.get(i);
            inventory.setItem(slot, item);
        }
        player.openInventory(inventory);
        return inventory;
    }

    public Inventory openPartyMemberMenu(Player player, Player partyMember) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.PARTY, player);
        inventory.setItem(22, ItemHelper.createPlayerHead(partyMember, false));
        inventory.setItem(29, ProfileItems.KICK_PARTY_MEMBER_ITEM);
        player.openInventory(inventory);
        return inventory;
    }
}
