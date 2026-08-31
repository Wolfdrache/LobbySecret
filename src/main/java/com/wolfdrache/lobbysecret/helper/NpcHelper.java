package com.wolfdrache.lobbysecret.helper;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.util.EulerAngle;

public class NpcHelper {
    public static final String npcTag = "LobbySecretNPC";

    public static ArmorStand summonArmorStandNpc(Location location) {
        ArmorStand armorStand = location.getWorld().spawn(location, ArmorStand.class);
        armorStand.customName(MessageHelper.createComponent("§3Lobby Secret NPC"));
        armorStand.setCustomNameVisible(true);
        armorStand.setArms(true);
        armorStand.setBasePlate(false);
        armorStand.setGravity(false);
        armorStand.setInvulnerable(true);

        // Head
        armorStand.setHeadPose(new EulerAngle(
                Math.toRadians(20),  // X
                Math.toRadians(0),   // Y
                Math.toRadians(0)    // Z
        ));

        // Body
        armorStand.setBodyPose(new EulerAngle(
                Math.toRadians(15),
                Math.toRadians(0),
                Math.toRadians(0)
        ));

        // Left arm
        armorStand.setLeftArmPose(new EulerAngle(
                Math.toRadians(-60),
                Math.toRadians(0),
                Math.toRadians(-20)
        ));

        // Right arm
        armorStand.setRightArmPose(new EulerAngle(
                Math.toRadians(-60),
                Math.toRadians(0),
                Math.toRadians(20)
        ));

        // Left leg
        armorStand.setLeftLegPose(new EulerAngle(
                Math.toRadians(-20),
                Math.toRadians(0),
                Math.toRadians(10)
        ));

        // Right leg
        armorStand.setRightLegPose(new EulerAngle(
                Math.toRadians(20),
                Math.toRadians(0),
                Math.toRadians(-10)
        ));

        EntityEquipment equipment = armorStand.getEquipment();
        equipment.setHelmet(ItemHelper.createTexturedHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzAxYjJjZWU2YjM2ODhmNzVlMDJlZjRhNzQwZWU2N2VhNDJhYzUzN2Q4Y2E0MDFjMjAwNjA4YWUwMjYwOGI1In19fQ=="));
        equipment.setChestplate(ItemHelper.createLeatherArmor(Material.LEATHER_CHESTPLATE, Color.LIME));
        equipment.setLeggings(ItemHelper.createLeatherArmor(Material.LEATHER_LEGGINGS, Color.LIME));
        equipment.setBoots(ItemHelper.createLeatherArmor(Material.LEATHER_BOOTS, Color.LIME));

        armorStand.addScoreboardTag(npcTag);
        return armorStand;
    }
}
