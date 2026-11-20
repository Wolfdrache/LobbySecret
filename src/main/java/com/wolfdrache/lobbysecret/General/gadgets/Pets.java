package com.wolfdrache.lobbysecret.General.gadgets;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

public enum Pets {
    DOG ("§6Hund", EntityType.WOLF, Material.WOLF_SPAWN_EGG),
    CREEPER ("§aCreeper", EntityType.CREEPER, Material.CREEPER_SPAWN_EGG),
    PIG ("§cSchwein", EntityType.PIG, Material.PIG_SPAWN_EGG),
    IRON_GOLEM ("§7Eisen Golem", EntityType.IRON_GOLEM, Material.IRON_GOLEM_SPAWN_EGG);

    public final String displayName;
    public final EntityType entityType;
    public final Material displayMaterial;

    Pets(String displayName, EntityType entityType, Material displayMaterial) {
        this.displayName = displayName;
        this.entityType = entityType;
        this.displayMaterial = displayMaterial;
    }
}
