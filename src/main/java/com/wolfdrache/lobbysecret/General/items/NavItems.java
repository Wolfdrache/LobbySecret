package com.wolfdrache.lobbysecret.General.items;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class NavItems {
    public static enum NavMode {
        PROFILE(false),
        TELEPORTER(false),
        TEAM_MENU(true);

        public final boolean isEnchanted;
        NavMode(boolean isEnchanted) {
            this.isEnchanted = isEnchanted;
        }
    }
    
    public static final ItemStack PREVIOUS_ARROW = ItemHelper.createNextArrow(false);
    public static final ItemStack NEXT_ARROW = ItemHelper.createNextArrow(true);
    public static final ItemStack returnItem = ItemHelper.createProfItem(Material.SPECTRAL_ARROW, "§cZurück");

    public static ItemStack PROFILE_ITEM (Player player) {
        return ItemHelper.createNavHead("§a§lMein Profil §7(Rechtsklick)", player, NavMode.PROFILE);
    }

    public static final ItemStack TELEPORTER_ITEM = ItemHelper.createNavItem(Material.COMPASS, "§e§lTeleporter §7(Rechtsklick)", NavMode.TELEPORTER);
    public static final ItemStack TEAM_MENU_ITEM = ItemHelper.createNavItem(Material.TNT, "§6§lTeam§7§l-§e§lMenü §7(Rechtsklick)", NavMode.TEAM_MENU);
}
