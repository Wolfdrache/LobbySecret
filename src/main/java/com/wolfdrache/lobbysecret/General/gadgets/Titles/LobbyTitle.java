package com.wolfdrache.lobbysecret.General.gadgets.Titles;

import org.bukkit.Material;

public class LobbyTitle {
    public final int id;
    public final String displayName;
    public final Material displayMaterial;
    public final int price;
    public LobbyTitle(int id, String displayName, Material displayMaterial, int price) {
        this.id = id;
        this.displayName = displayName;
        this.displayMaterial = displayMaterial;
        this.price = price;
    }
}
