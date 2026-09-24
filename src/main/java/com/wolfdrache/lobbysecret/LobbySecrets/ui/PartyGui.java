package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.helper.MessageHelper;
import com.wolfdrache.party.api.PartyService;

public class PartyGui implements Listener {
    private final PartyService partyService;
    private final LobbySecretGui lobbySecretGui;

    private static class Data {
        public int page;
        public Inventory inventory;
        public Data(int page, Inventory inventory) {
            this.page = page;
            this.inventory = inventory;
        }
    }

    private final Map<Player, Data> playerDataMap = new HashMap<>();

    private final List<Integer> freeSlots = new ArrayList<>(List.of(
        19, 20, 21, 22, 23, 24, 25,
        28, 29, 30, 31, 32, 33, 34,
        37, 38, 39, 40, 41, 42, 43)
    );

    public PartyGui(PartyService partyService, LobbySecretGui lobbySecretGui) {
        this.partyService = partyService;
        this.lobbySecretGui = lobbySecretGui;
    }

    private int calculateMaxPages(Player player) {
        int maxPages = partyService.getPartyMembers(player).size() / freeSlots.size();
        if (partyService.getPartyMembers(player).size() % freeSlots.size() == 0) {
            maxPages--;
        }
        return maxPages;
    }
    public void open(Player player, int page) {
        Inventory inventory = Bukkit.createInventory(null, 54, MessageHelper.createComponent("§9Party"));
        for (int i = 0; i < inventory.getSize(); i++) {
            if (!freeSlots.contains(i)) {
                inventory.setItem(i, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
            }
        }

        inventory.setItem(0, new ItemStack(Material.WRITABLE_BOOK));
        inventory.setItem(1, ItemHelper.createTexturedHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNzZjYmFlNzI0NmNjMmM2ZTg4ODU4NzE5OGM3OTU5OTc5NjY2YjRmNWE0MDg4ZjI0ZTI2ZTA3NWYxNDBhZTZjMyJ9fX0="));
        inventory.setItem(2, NavItems.PARTY_ITEM);
        inventory.setItem(3, ItemHelper.createFillerItem(Material.GRAY_STAINED_GLASS_PANE));
        inventory.setItem(4, ItemHelper.createPlayerHead(player));
        inventory.setItem(5, new ItemStack(Material.NETHER_STAR));
        inventory.setItem(6, NavItems.SECRET_ITEM);
        inventory.setItem(7, ItemHelper.createFillerItem(Material.GRAY_STAINED_GLASS_PANE));
        inventory.setItem(8, new ItemStack(Material.COMPARATOR));
        inventory.setItem(11, ItemHelper.createFillerItem(Material.LIME_STAINED_GLASS_PANE));
        inventory.setItem(18, ItemHelper.createFillerItem(Material.BLUE_STAINED_GLASS_PANE));
        inventory.setItem(26, ItemHelper.createFillerItem(Material.BLUE_STAINED_GLASS_PANE));
        inventory.setItem(27, ItemHelper.createFillerItem(Material.BLUE_STAINED_GLASS_PANE));
        inventory.setItem(35, ItemHelper.createFillerItem(Material.BLUE_STAINED_GLASS_PANE));
        inventory.setItem(36, ItemHelper.createFillerItem(Material.BLUE_STAINED_GLASS_PANE));
        inventory.setItem(44, ItemHelper.createFillerItem(Material.BLUE_STAINED_GLASS_PANE));
        inventory.setItem(45, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        inventory.setItem(53, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));

        if (partyService.isInParty(player)) {
            if (page > 0) {
                inventory.setItem(45, NavItems.PREVIOUS_ARROW);
            }
            if (page < calculateMaxPages(player)) {
                inventory.setItem(53, NavItems.NEXT_ARROW);
            }

            List<Player> partyMembers;
            int firstMember = page * freeSlots.size();
            int lastMember = Math.min(firstMember + freeSlots.size(), partyService.getPartyMembers(player).size());
            partyMembers = partyService.getPartyMembers(player).subList(firstMember, lastMember);
            for (int i = 0; i < partyMembers.size(); i++) {
                Player partyMember = partyMembers.get(i);
                inventory.setItem(freeSlots.get(i), ItemHelper.createPlayerHead(partyMember));
            }
        } else {
            inventory.setItem(31, ItemHelper.createNavItem(Material.BARRIER, "§cDu bist in keiner Party"));
        }
        
        playerDataMap.put(player, new Data(page, inventory));
        player.openInventory(inventory);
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
            open(player, data.page - 1);
        } else if (clickedItem.equals(NavItems.NEXT_ARROW)) {
            open(player, data.page + 1);
        } else if (clickedItem.equals(NavItems.SECRET_ITEM)) {
            lobbySecretGui.open(player, 0);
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
