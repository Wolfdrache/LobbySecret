package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.LobbySecrets.ProfileItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.party.api.PartyService;

public class PartyGui {

    public final Map<Player, Map<Integer, Player>> partyPages = new HashMap<>();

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
            Player partyLeader = partyService.getPartyLeader(player);
            Map<Integer, Player> pageMap = new HashMap<>();
            for (int i = 0; i < partyMembers.size(); i++) {
                Player partyMember = partyMembers.get(i);
                int slot = LobbyInvHelper.freeSlots.get(i);
                inventory.setItem(slot, ItemHelper.createPartyMemberHead(partyMember, partyMember.equals(partyLeader)));
                pageMap.put(slot, partyMember);
            }
            partyPages.put(player, pageMap);
        } else {
            inventory.setItem(31, ItemHelper.createProfItem(Material.BARRIER, "§cDu bist in keiner Party"));
        }
        player.openInventory(inventory);
        return inventory;
    }

    public Inventory openPartyMemberMenu(Player player, Player partyMember) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.PARTY, player);
        inventory.setItem(22, ItemHelper.createPlayerHead(partyMember));
        inventory.setItem(29, ProfileItems.KICK_PARTY_MEMBER_ITEM);
        player.openInventory(inventory);
        return inventory;
    }
}
