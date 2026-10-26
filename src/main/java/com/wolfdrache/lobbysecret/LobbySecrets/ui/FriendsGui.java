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
        inventory.setItem(31, NavItems.Friend_REQUEST_ITEM);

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

    public Inventory openFriendsMenu(Player player, OfflinePlayer friend, boolean canInvite, boolean areFriends) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.FRIENDS, player);
        inventory.setItem(22, ItemHelper.createPlayerHead(friend, true));
        if (areFriends) {
            inventory.setItem(29, NavItems.REMOVE_FRIEND_ITEM);
            inventory.setItem(33, canInvite ? NavItems.PARTY_INVITE_ITEM : NavItems.PARTY_INVITE_ITEM_Disabled);
        } else {
            inventory.setItem(29, NavItems.DENY_FRIEND_REQUEST_ITEM);
            inventory.setItem(33, NavItems.ACCEPT_FRIEND_REQUEST_ITEM);
        }
        player.openInventory(inventory);
        return inventory;
    }

    public Inventory openFriendRequests(Player player, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.FRIEND_REQUESTS, player);
        inventory.setItem(31, NavItems.Friend_REQUEST_ITEM);

        if (friendsService.getFriendRequests(player).size() > 0) {
            if (page > 0) {
                inventory.setItem(45, NavItems.PREVIOUS_ARROW);
            }
            if (page < LobbyInvHelper.calculateMaxPages(friendsService.getFriendRequests(player))) {
                inventory.setItem(53, NavItems.NEXT_ARROW);
            }

            List<OfflinePlayer> friends;
            int firstFriend = page * LobbyInvHelper.freeSlots.size();
            int lastFriend = Math.min(firstFriend + LobbyInvHelper.freeSlots.size(), friendsService.getFriendRequests(player).size());
            friends = friendsService.getFriendRequests(player).subList(firstFriend, lastFriend);
            Map<Integer, OfflinePlayer> friendsPage = new HashMap<>();
            for (int i = 0; i < friends.size(); i++) {
                OfflinePlayer friend = friends.get(i);
                inventory.setItem(LobbyInvHelper.freeSlots.get(i), ItemHelper.createPlayerHead(friend, true));
                friendsPage.put(LobbyInvHelper.freeSlots.get(i), friend);
            }
            friendsPages.put(player, friendsPage);
        } else {
            inventory.setItem(31, ItemHelper.createNavItem(Material.BARRIER, "§cDu hast keine Freundschaftsanfragen"));
        }
        player.openInventory(inventory);
        return inventory;
    }
}
