package com.wolfdrache.lobbysecret.models;

import org.bukkit.Location;
import org.bukkit.Material;

public record LobbySecretData(
    int number,
    String name,
    Location location,
    int reward,
    Material material,
    String headTexture,
    String playerName,
    int radius
) { }
