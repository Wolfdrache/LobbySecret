package com.wolfdrache.lobbysecret.General.gadgets.Titles;

import org.bukkit.entity.TextDisplay;

import java.util.List;

public class PlayerTitles {
    public LobbyTitle selectedTitle;
    public List<LobbyTitle> boughtTitles;
    public TextDisplay titleDisplay;
    public PlayerTitles(LobbyTitle selectedTitle, List<LobbyTitle> boughtTitles) {
        this.selectedTitle = selectedTitle;
        this.boughtTitles = boughtTitles;
    }
}
