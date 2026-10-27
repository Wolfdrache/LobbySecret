package com.wolfdrache.lobbysecret.General.items;

import java.util.List;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class TeleporterItems {
    public static ItemStack lobbyItem = ItemHelper.createTeleporterItem(Material.NETHER_STAR, "§6Spawn", List.of("", "§7Bringt dich zurück zum Spawn"));
    public static ItemStack museumItem = ItemHelper.createTeleporterItem(Material.END_CRYSTAL, "§6Museum", List.of("", "§7Bringt dich zum Museum"));
}
