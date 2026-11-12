package com.wolfdrache.lobbysecret.LobbySecrets.helper;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.LobbySecrets.ProfileItems;

public class LobbyInvHelper {
    public enum LobbyInvType {
        FRIENDS ("§2Freunde", 10, Material.GREEN_STAINED_GLASS_PANE),
        FRIEND_REQUESTS ("§eFreundschaftsanfragen", 9, Material.YELLOW_STAINED_GLASS_PANE),
        PARTY ("§9Party", 11, Material.BLUE_STAINED_GLASS_PANE),
        SECRET ("§6Lobby-Secrets", 15, Material.ORANGE_STAINED_GLASS_PANE),
        PROFILE ("§5Dein Profil", 13, Material.PURPLE_STAINED_GLASS_PANE),
        CONFIGURATION ("§3Einstellungen", 17, Material.CYAN_STAINED_GLASS_PANE),
        ACHIEVEMENTS ("§dErfolge", 14, Material.MAGENTA_STAINED_GLASS_PANE);

        public final String title;
        public final int slot;
        public final Material borderMaterial;

        LobbyInvType(String title, int slot, Material borderMaterial) {
            this.title = title;
            this.slot = slot;
            this.borderMaterial = borderMaterial;
        }
    }

    public static final List<Integer> freeSlots = new ArrayList<>(List.of(
        19, 20, 21, 22, 23, 24, 25,
                    28, 29, 30, 31, 32, 33, 34,
                    37, 38, 39, 40, 41, 42, 43)
    );

    public static int calculateMaxPages(List<?> list) {
        return calculateMaxPages(list, freeSlots);
    }
    public static int calculateMaxPages(List<?> list, List<?> freeSlotsList) {
        int maxPages = list.size() / freeSlotsList.size();
        if (list.size() % freeSlotsList.size() == 0) {
            maxPages--;
        }
        return maxPages;
    }

    public static Inventory createBaseInventory(LobbyInvType type, Player player) {
        Inventory inventory = Bukkit.createInventory(null, 54, Helper.createComponent(type.title));
        for (int i = 0; i < inventory.getSize(); i++) {
            if (!freeSlots.contains(i)) {
                inventory.setItem(i, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
            }
        }

        inventory.setItem(0, ProfileItems.Friend_REQUEST_ITEM);
        inventory.setItem(1, ProfileItems.FRIENDS_ITEM);
        inventory.setItem(2, ProfileItems.PARTY_ITEM);
        inventory.setItem(3, ItemHelper.createFillerItem(Material.GRAY_STAINED_GLASS_PANE));
        inventory.setItem(4, ProfileItems.PROFILE_ITEM(player));
        inventory.setItem(5, ProfileItems.ACHIEVEMENTS_ITEM);
        inventory.setItem(6, ProfileItems.SECRET_ITEM);
        inventory.setItem(7, ItemHelper.createFillerItem(Material.GRAY_STAINED_GLASS_PANE));
        inventory.setItem(8, ProfileItems.CONFIGURATION_ITEM);
        if (type.slot >= 0) {
            inventory.setItem(type.slot, ItemHelper.createFillerItem(Material.LIME_STAINED_GLASS_PANE));
        }
        inventory.setItem(18, ItemHelper.createFillerItem(type.borderMaterial));
        inventory.setItem(26, ItemHelper.createFillerItem(type.borderMaterial));
        inventory.setItem(27, ItemHelper.createFillerItem(type.borderMaterial));
        inventory.setItem(35, ItemHelper.createFillerItem(type.borderMaterial));
        inventory.setItem(36, ItemHelper.createFillerItem(type.borderMaterial));
        inventory.setItem(44, ItemHelper.createFillerItem(type.borderMaterial));
        inventory.setItem(45, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        inventory.setItem(53, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        return inventory;
    }
}
