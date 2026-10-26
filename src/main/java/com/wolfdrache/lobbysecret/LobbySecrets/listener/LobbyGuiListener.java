package com.wolfdrache.lobbysecret.LobbySecrets.listener;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.friends.FriendsService;
import com.wolfdrache.lobbysecret.LobbySecrets.NavItems;
import com.wolfdrache.lobbysecret.LobbySecrets.SecretManager;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.FriendsGui;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.LobbySecretGui;
import com.wolfdrache.lobbysecret.LobbySecrets.ui.PartyGui;
import com.wolfdrache.party.api.PartyService;

public class LobbyGuiListener implements Listener {
    private static class Data {
        public int page;
        public Inventory inventory;
        public LobbyInvHelper.LobbyInvType type;
        public Data(int page, Inventory inventory, LobbyInvHelper.LobbyInvType type) {
            this.page = page;
            this.inventory = inventory;
            this.type = type;
        }
    }

    private final LobbySecretGui lobbySecretGui;
    private final FriendsGui friendsGui;
    private final PartyGui partyGui;

    private final Map<Player, Data> playerDataMap = new HashMap<>();

    public LobbyGuiListener(SecretManager secretManager, FriendsService friendsService, PartyService partyService) {
        this.lobbySecretGui = new LobbySecretGui(secretManager);
        this.friendsGui = new FriendsGui(friendsService);
        this.partyGui = new PartyGui(partyService);
    }
    
    public void openGui(LobbyInvHelper.LobbyInvType type, Player player, int page) {
        Inventory inventory = null;
        switch (type) {
            case SECRET:
                inventory = lobbySecretGui.open(player, page);
                break;
            case FRIENDS:
                inventory = friendsGui.open(player, page);
                break;
            case PARTY:
                inventory = partyGui.open(player, page);
                break;
        }
        playerDataMap.put(player, new Data(page, inventory, type));
    }

    @EventHandler 
    public void onInventoryClick(InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        if (!playerDataMap.containsKey(player)) return;
        Data data = playerDataMap.get(player);
        if (!event.getView().getTopInventory().equals(data.inventory)) return;
        event.setCancelled(true);
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;
        if (clickedItem.equals(NavItems.PREVIOUS_ARROW)) {
            openGui(data.type, player, data.page - 1);
        } else if (clickedItem.equals(NavItems.NEXT_ARROW)) {
            openGui(data.type, player, data.page + 1);
        } else if (clickedItem.equals(NavItems.SECRET_ITEM)) {
            openGui(LobbyInvHelper.LobbyInvType.SECRET, player, 0);
        } else if (clickedItem.equals(NavItems.FRIENDS_ITEM)) {
            openGui(LobbyInvHelper.LobbyInvType.FRIENDS, player, 0);
        } else if (clickedItem.equals(NavItems.PARTY_ITEM)) {
            openGui(LobbyInvHelper.LobbyInvType.PARTY, player, 0);
        }
    }
    
    @EventHandler 
    public void onInventoryClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        if (!playerDataMap.containsKey(player)) return;
        if (event.getView().getTopInventory().equals(playerDataMap.get(player).inventory)) {
            playerDataMap.remove(player);
        }
    }
}
