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
import com.wolfdrache.friends.FriendData;
import com.wolfdrache.friends.FriendsService;

public class FriendsGui {

    public final Map<Player, Map<Integer, FriendData>> friendsPages = new HashMap<>();

    private final FriendsService friendsService;

    public FriendsGui(FriendsService friendsService) {
        this.friendsService = friendsService;
    }

    public Inventory open(Player player, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.FRIENDS, player);

        if (!friendsService.getFriends(player).isEmpty()) {
            if (page > 0) {
                inventory.setItem(45, NavItems.PREVIOUS_ARROW);
            }
            if (page < LobbyInvHelper.calculateMaxPages(friendsService.getFriends(player))) {
                inventory.setItem(53, NavItems.NEXT_ARROW);
            }

            List<FriendData> friends;
            int firstFriend = page * LobbyInvHelper.freeSlots.size();
            int lastFriend = Math.min(firstFriend + LobbyInvHelper.freeSlots.size(), friendsService.getFriends(player).size());
            friends = friendsService.getFriends(player).subList(firstFriend, lastFriend);
            Map<Integer, FriendData> friendsPage = new HashMap<>();
            for (int i = 0; i < friends.size(); i++) {
                FriendData friendData = friends.get(i);
                inventory.setItem(LobbyInvHelper.freeSlots.get(i), ItemHelper.createFriendHead(friendData, true));
                friendsPage.put(LobbyInvHelper.freeSlots.get(i), friendData);
            }
            friendsPages.put(player, friendsPage);
        } else {
            inventory.setItem(31, ItemHelper.createProfItem(Material.BARRIER, "§cDu hast keine Freunde"));
        }
        player.openInventory(inventory);
        return inventory; 
    }

    public Inventory openFriendsMenu(Player player, FriendData friend, boolean canInvite, boolean areFriends) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.FRIENDS, player);
        inventory.setItem(22, ItemHelper.createFriendHead(friend, areFriends));
        inventory.setItem(29, areFriends ? ProfileItems.REMOVE_FRIEND_ITEM : ProfileItems.DENY_FRIEND_REQUEST_ITEM);
        inventory.setItem(33, areFriends ? (canInvite ? ProfileItems.PARTY_INVITE_ITEM : ProfileItems.PARTY_INVITE_ITEM_Disabled) : ProfileItems.ACCEPT_FRIEND_REQUEST_ITEM);
        player.openInventory(inventory);
        return inventory;
    }

    public Inventory openFriendRequests(Player player, int page) {
        Inventory inventory = LobbyInvHelper.createBaseInventory(LobbyInvHelper.LobbyInvType.FRIEND_REQUESTS, player);

        if (!friendsService.getFriendRequests(player).isEmpty()) {
            if (page > 0) {
                inventory.setItem(45, NavItems.PREVIOUS_ARROW);
            }
            if (page < LobbyInvHelper.calculateMaxPages(friendsService.getFriendRequests(player))) {
                inventory.setItem(53, NavItems.NEXT_ARROW);
            }

            List<FriendData> friends;
            int firstFriend = page * LobbyInvHelper.freeSlots.size();
            int lastFriend = Math.min(firstFriend + LobbyInvHelper.freeSlots.size(), friendsService.getFriendRequests(player).size());
            friends = friendsService.getFriendRequests(player).subList(firstFriend, lastFriend);
            Map<Integer, FriendData> friendsPage = new HashMap<>();
            for (int i = 0; i < friends.size(); i++) {
                FriendData friendData = friends.get(i);
                inventory.setItem(LobbyInvHelper.freeSlots.get(i), ItemHelper.createFriendHead(friendData, false));
                friendsPage.put(LobbyInvHelper.freeSlots.get(i), friendData);
            }
            friendsPages.put(player, friendsPage);
        } else {
            inventory.setItem(31, ItemHelper.createProfItem(Material.BARRIER, "§cDu hast keine Freundschaftsanfragen"));
        }
        player.openInventory(inventory);
        return inventory;
    }
}
