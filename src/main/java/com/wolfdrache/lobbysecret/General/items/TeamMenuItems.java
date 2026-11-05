package com.wolfdrache.lobbysecret.General.items;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class TeamMenuItems {
    public static final ItemStack BuilderTools = ItemHelper.createProfItem(Material.GOLDEN_PICKAXE, "§eBuilder §7Tools");
    public static final ItemStack DevTools = ItemHelper.createProfItem(Material.GOLDEN_PICKAXE, "§9Dev §7Tools");
    public static final ItemStack SupModTools = ItemHelper.createProfItem(Material.FILLED_MAP, "§2Mod§7/§aSup §7Tools");
    public static final ItemStack AdminTools = ItemHelper.createProfItem(Material.COMMAND_BLOCK, "§4Admin §7Tools");
    public static final ItemStack notAllowed = ItemHelper.createProfItem(Material.BARRIER, "§cNicht erlaubt");

    public static final ItemStack reportsItem = ItemHelper.createProfItem(Material.PAPER, "§cReports");
    public static final ItemStack lobbyBuildItem = ItemHelper.createProfItem(Material.BRICKS, "§6Lobby §eBuild");
}
