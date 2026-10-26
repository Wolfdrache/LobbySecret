package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.NavItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.party.api.PartyService;

public class PartyGui {

    private final PartyService partyService;

    public PartyGui(PartyService partyService) {
        this.partyService = partyService;
    }

    public Inventory open(Player player, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.PARTY, player);

        if (partyService.isInParty(player)) {
            if (page > 0) {
                inventory.setItem(45, NavItems.PREVIOUS_ARROW);
            }
            if (page < LobbyInvHelper.calculateMaxPages(partyService.getPartyMembers(player))) {
                inventory.setItem(53, NavItems.NEXT_ARROW);
            }

            List<Player> partyMembers;
            int firstMember = page * LobbyInvHelper.freeSlots.size();
            int lastMember = Math.min(firstMember + LobbyInvHelper.freeSlots.size(), partyService.getPartyMembers(player).size());
            partyMembers = partyService.getPartyMembers(player).subList(firstMember, lastMember);
            for (int i = 0; i < partyMembers.size(); i++) {
                Player partyMember = partyMembers.get(i);
                inventory.setItem(LobbyInvHelper.freeSlots.get(i), ItemHelper.createPlayerHead(partyMember, false));
            }
        } else {
            inventory.setItem(31, ItemHelper.createNavItem(Material.BARRIER, "§cDu bist in keiner Party"));
        }
        player.openInventory(inventory);
        return inventory;
    }
}
