package com.wolfdrache.lobbysecret.General.gadgets.Pets;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

public enum Pets {
    DOG ("§6Hund", EntityType.WOLF, Material.WOLF_SPAWN_EGG),
    CREEPER ("§aCreeper", EntityType.CREEPER, Material.CREEPER_SPAWN_EGG),
    PIG ("§cSchwein", EntityType.PIG, Material.PIG_SPAWN_EGG),
    IRON_GOLEM ("§7Eisen Golem", EntityType.IRON_GOLEM, Material.IRON_GOLEM_SPAWN_EGG),
    ZOMBIE ("§2Zombie", EntityType.ZOMBIE, Material.ZOMBIE_SPAWN_EGG),
    SKELETON ("§fSkelett", EntityType.SKELETON, Material.SKELETON_SPAWN_EGG),
    COW ("§eKuh", EntityType.COW, Material.COW_SPAWN_EGG),
    AXOLOTL ("§dAxolotl", EntityType.AXOLOTL, Material.AXOLOTL_SPAWN_EGG),
    PARROT ("§4Papagei", EntityType.PARROT, Material.PARROT_SPAWN_EGG),
    WITHER_SKELETON ("§8Wither Skelett", EntityType.WITHER_SKELETON, Material.WITHER_SKELETON_SPAWN_EGG),
    CAT ("§7Katze", EntityType.CAT, Material.CAT_SPAWN_EGG),
    FOX ("§6Fuchs", EntityType.FOX, Material.FOX_SPAWN_EGG),
    SHEEP ("§fSchaf", EntityType.SHEEP, Material.SHEEP_SPAWN_EGG),
    RABBIT ("§cHase", EntityType.RABBIT, Material.RABBIT_SPAWN_EGG),
    TURTLE ("§aSchildkröte", EntityType.TURTLE, Material.TURTLE_SPAWN_EGG),
    PANDA ("§fP§0a§fn§0d§fa", EntityType.PANDA, Material.PANDA_SPAWN_EGG),
    DOLPHIN ("§bDelfin", EntityType.DOLPHIN, Material.DOLPHIN_SPAWN_EGG);

    public final String displayName;
    public final EntityType entityType;
    public final Material displayMaterial;

    Pets(String displayName, EntityType entityType, Material displayMaterial) {
        this.displayName = displayName;
        this.entityType = entityType;
        this.displayMaterial = displayMaterial;
    }
}
