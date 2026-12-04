package com.wolfdrache.lobbysecret.General.gadgets;

import com.wolfdrache.helper.Helper;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class GadgetItems {
    public final static ItemStack petsItem = ItemHelper.createProfItem(Material.SADDLE, "§6Haustiere");
    public final static ItemStack ggItem = Helper.createItemWithLore(Material.GREEN_DYE, "§aGG §7Anpassen", "", "§7Links klicken für Favoriten", "§7Rechts klicken für Auswahl");
    public final static ItemStack bgItem = Helper.createItemWithLore(Material.RED_DYE, "§cBG §7Anpassen", "", "§7Links klicken für Favoriten", "§7Rechts klicken für Auswahl");
    public final static ItemStack armorItem = Helper.hideAttributes(ItemHelper.createProfItem(ItemHelper.createLeatherArmor(Material.LEATHER_CHESTPLATE, Color.RED), "§4Rüstungen"));
    public final static ItemStack titleItem = ItemHelper.createProfItem(Material.NAME_TAG, "§bTitel");
    public final static ItemStack effectItem = Helper.hideAttributes(ItemHelper.createProfItem(Material.POTION, "§dEffekte"));
    public final static ItemStack resetAllItem = ItemHelper.createProfItem(Material.BARRIER, "§cAlles zurücksetzen");
    public final static ItemStack ownGgBgItem = Helper.createNamedItem(Material.ANVIL, "§eEigene GG/BG Nachricht");

    public final static ItemStack notImplementedItem = ItemHelper.createProfItem(Material.BARRIER, "§cNoch nicht implementiert");
}
