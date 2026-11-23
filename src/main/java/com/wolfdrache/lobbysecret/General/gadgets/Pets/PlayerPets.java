package com.wolfdrache.lobbysecret.General.gadgets.Pets;

import org.bukkit.entity.Entity;

import java.util.List;

public class PlayerPets {
    public Pets selectedPet;
    public List<Pets> boughtPets;
    public Entity petEntity;

    public PlayerPets(Pets selectedPet, List<Pets> boughtPets) {
        this.selectedPet = selectedPet;
        this.boughtPets = boughtPets;
    }
}
