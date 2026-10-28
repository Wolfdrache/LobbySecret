package com.wolfdrache.lobbysecret.General.items;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class NavItems {
    public static enum NavMode {
        PROFILE,
        TELEPORTER
    }

    public static ItemStack PROFILE_ITEM (Player player) {
        return ItemHelper.createNavHead("§a§lMein Profil §7(Rechtsklick)", player, NavMode.PROFILE);
    }

    public static final ItemStack TELEPORTER_ITEM = ItemHelper.createNavItem(org.bukkit.Material.COMPASS, "§e§lTeleporter §7(Rechtsklick)", NavMode.TELEPORTER);
}
