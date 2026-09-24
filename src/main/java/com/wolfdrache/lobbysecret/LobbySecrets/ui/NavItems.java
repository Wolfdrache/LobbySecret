package com.wolfdrache.lobbysecret.LobbySecrets.ui;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class NavItems {
    public static final ItemStack PREVIOUS_ARROW = ItemHelper.createNextArrow(false);
    public static final ItemStack NEXT_ARROW = ItemHelper.createNextArrow(true);

    public static final ItemStack SECRET_ITEM = ItemHelper.createNavItem(Material.TOTEM_OF_UNDYING, "§6Lobby Secrets");
    public static final ItemStack PARTY_ITEM = ItemHelper.createNavItem(Material.CAKE, "§9Party");
}
