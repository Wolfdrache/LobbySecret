package com.wolfdrache.lobbysecret.General.gadgets;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class GadgetItems {
    public final static ItemStack petsItem = ItemHelper.createProfItem(Material.SADDLE, "§6Haustiere");
    public final static ItemStack ggItem = ItemHelper.createProfItem(Material.PAPER, "§aGG §7Anpassen");
    public final static ItemStack armorItem = ItemHelper.createProfItem(ItemHelper.createLeatherArmor(Material.LEATHER_CHESTPLATE, Color.RED), "§4Rüstungen");
    public final static ItemStack titleItem = ItemHelper.createProfItem(Material.NAME_TAG, "§bTitel");
    public final static ItemStack effectItem = ItemHelper.createProfItem(Material.POTION, "§dEffekte");
}
