package com.wolfdrache.lobbysecret.General.gadgets.Pets;

import java.util.List;

import com.wolfdrache.lobbysecret.General.gadgets.helper.GadgetsGuiHelper;
import com.wolfdrache.lobbysecret.General.items.NavItems;
import com.wolfdrache.lobbysecret.LobbySecrets.helper.LobbyInvHelper;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class PetsGui {
    private final PetManager petManager;

    public PetsGui (PetManager petManager) {
        this.petManager = petManager;
    }

    public Inventory openPets(Player player, int page) {
        Inventory gui = GadgetsGuiHelper.createBaseInventory(GadgetsGuiHelper.Gadgets.Pets);

        int firstPet = page * GadgetsGuiHelper.freeSlots.size();
        int lastPet = Math.min(firstPet + GadgetsGuiHelper.freeSlots.size(), Pets.values().length);
        List<Pets> pets = List.of(Pets.values());
        pets = pets.subList(firstPet, lastPet);
        for (int i = 0; i < pets.size(); i++) {
            Pets pet = pets.get(i);
            gui.setItem(GadgetsGuiHelper.freeSlots.get(i), ItemHelper.createPetItem(pet, petManager.getPlayerPets(player), player, petManager.getPetPrice(pet)));
        }
        if (page > 0) {
            gui.setItem(2, NavItems.PREVIOUS_ARROW);
        }
        if (page < LobbyInvHelper.calculateMaxPages(List.of(Pets.values()), GadgetsGuiHelper.freeSlots)) {
            gui.setItem(8, NavItems.NEXT_ARROW);
        }
        player.openInventory(gui);
        return gui;
    }
}
