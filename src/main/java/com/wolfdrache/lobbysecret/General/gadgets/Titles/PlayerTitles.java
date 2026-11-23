package com.wolfdrache.lobbysecret.General.gadgets.Titles;

import org.bukkit.entity.ArmorStand;

import java.util.List;

public class PlayerTitles {
    public LobbyTitle selectedTitle;
    public List<LobbyTitle> boughtTitles;
    public ArmorStand titleArmorStand;
    public PlayerTitles(LobbyTitle selectedTitle, List<LobbyTitle> boughtTitles) {
        this.selectedTitle = selectedTitle;
        this.boughtTitles = boughtTitles;
    }
}
