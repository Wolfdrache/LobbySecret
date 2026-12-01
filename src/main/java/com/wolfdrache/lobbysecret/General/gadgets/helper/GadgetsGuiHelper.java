package com.wolfdrache.lobbysecret.General.gadgets.helper;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.gadgets.GadgetItems;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;

import java.util.List;

public class GadgetsGuiHelper {
    public enum Gadgets {
        Pets ("§6Haustiere", 10),
        Titles ("§bTitel", 38),
        Armors ("§4Rüstungen", 19),
        Effects ("§dEffekte", 28),
        GG ("§aGG §8Anpassen", 39),
        BG ("§cBG §8Anpassen", 40);

        public final String title;
        public final int slot;
        Gadgets(String title, int slot) {
            this.title = title;
            this.slot = slot;
        }
    }

    public static final List<Integer> categorySlots = List.of(9, 18, 27, 47, 48, 49, 50, 51, 52, 53);
    public static final List<Integer> freeSlots = List.of(11, 12, 13, 14, 15, 16, 17,
            20, 21, 22, 23, 24, 25, 26,
            29, 30, 31, 32, 33, 34, 35);

    public static Inventory createBaseInventory(Gadgets gadget) {
        Inventory gui = Bukkit.createInventory(null, 54, Helper.createComponent(gadget.title));
        for (int i = 0; i < gui.getSize(); i++) {
            if (!freeSlots.contains(i) && !categorySlots.contains(i)) {
                gui.setItem(i, ItemHelper.createFillerItem(Material.BLACK_STAINED_GLASS_PANE));
            }
        }
        gui.setItem(gadget.slot, ItemHelper.createFillerItem(Material.LIME_STAINED_GLASS_PANE));
        gui.setItem(2, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(8, ItemHelper.createFillerItem(Material.WHITE_STAINED_GLASS_PANE));
        gui.setItem(45, GadgetItems.resetAllItem);

        gui.setItem(9, GadgetItems.petsItem);
        gui.setItem(18, GadgetItems.armorItem);
        gui.setItem(27, GadgetItems.effectItem);
        gui.setItem(47, GadgetItems.titleItem);
        gui.setItem(48, GadgetItems.ggItem);
        gui.setItem(49, GadgetItems.bgItem);
        return gui;
    }
}
