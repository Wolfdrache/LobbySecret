package com.wolfdrache.lobbysecret.MinecartRoad;

import org.bukkit.Location;

public record RoadModel(
    Location start,
    Location end,
    Location button,
    Location wrongWay
) { }
