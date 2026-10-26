package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.NavItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.friends.FriendsService;

public class FriendsGui {

    public final Map<Player, Map<Integer, OfflinePlayer>> friendsPages = new HashMap<>();

    private final FriendsService friendsService;

    public FriendsGui(FriendsService friendsService) {
        this.friendsService = friendsService;
    }

    public Inventory open(Player player, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.FRIENDS, player);

        if (friendsService.getFriends(player).size() > 0) {
            if (page > 0) {
                inventory.setItem(45, NavItems.PREVIOUS_ARROW);
            }
            if (page < LobbyInvHelper.calculateMaxPages(friendsService.getFriends(player))) {
                inventory.setItem(53, NavItems.NEXT_ARROW);
            }

            List<OfflinePlayer> friends;
            int firstFriend = page * LobbyInvHelper.freeSlots.size();
            int lastFriend = Math.min(firstFriend + LobbyInvHelper.freeSlots.size(), friendsService.getFriends(player).size());
            friends = friendsService.getFriends(player).subList(firstFriend, lastFriend);
            Map<Integer, OfflinePlayer> friendsPage = new HashMap<>();
            for (int i = 0; i < friends.size(); i++) {
                OfflinePlayer friend = friends.get(i);
                inventory.setItem(LobbyInvHelper.freeSlots.get(i), ItemHelper.createPlayerHead(friend, true));
                friendsPage.put(LobbyInvHelper.freeSlots.get(i), friend);
            }
            friendsPages.put(player, friendsPage);
        } else {
            inventory.setItem(31, ItemHelper.createNavItem(Material.BARRIER, "§cDu hast keine Freunde"));
        }
        player.openInventory(inventory);
        return inventory; 
    }

    public Inventory openFriendsMenu(Player player, OfflinePlayer friend, boolean canInvite) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.FRIENDS, player);
        inventory.setItem(22, ItemHelper.createPlayerHead(friend, true));
        inventory.setItem(29, NavItems.REMOVE_FRIEND_ITEM);
        inventory.setItem(33, canInvite ? NavItems.PARTY_INVITE_ITEM : NavItems.PARTY_INVITE_ITEM_Disabled);
        player.openInventory(inventory);
        return inventory;
    }
}
