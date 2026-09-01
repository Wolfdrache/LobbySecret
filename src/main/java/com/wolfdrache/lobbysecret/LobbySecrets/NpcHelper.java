package com.wolfdrache.lobbysecret.LobbySecrets;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.util.EulerAngle;

import com.wolfdrache.lobbysecret.General.helper.ItemHelper;
import com.wolfdrache.lobbysecret.General.helper.MessageHelper;

public class NpcHelper {
    public static final String npcTag = "LobbySecretNPC";

    public static ArmorStand summonArmorStandNpc(Location location) {
        ArmorStand armorStand = location.getWorld().spawn(location, ArmorStand.class);
        armorStand.customName(MessageHelper.createComponent("§aLobby Secret NPC"));
        armorStand.setCustomNameVisible(true);
        armorStand.setArms(true);
        armorStand.setBasePlate(false);
        armorStand.setGravity(false);
        armorStand.setInvulnerable(true);

        // Head
        armorStand.setHeadPose(new EulerAngle(
                Math.toRadians(2.40),  // X
                Math.toRadians(3.90),   // Y
                Math.toRadians(0.0)    // Z
        ));

        // Body
        armorStand.setBodyPose(new EulerAngle(
                Math.toRadians(0.0),
                Math.toRadians(3.80),
                Math.toRadians(0.0)
        ));

        // Left arm
        armorStand.setLeftArmPose(new EulerAngle(
                Math.toRadians(-82.0),
                Math.toRadians(-24.0),
                Math.toRadians(23.0)
        ));

        // Right arm
        armorStand.setRightArmPose(new EulerAngle(
                Math.toRadians(-45.0),
                Math.toRadians(33.0),
                Math.toRadians(-3.0)
        ));

        // Left leg
        armorStand.setLeftLegPose(new EulerAngle(
                Math.toRadians(-1.0),
                Math.toRadians(-21.0),
                Math.toRadians(-4.0)
        ));

        // Right leg
        armorStand.setRightLegPose(new EulerAngle(
                Math.toRadians(-30.0),
                Math.toRadians(0.0),
                Math.toRadians(15.0)
        ));

        EntityEquipment equipment = armorStand.getEquipment();
        equipment.setHelmet(ItemHelper.getSecretPresent());
        equipment.setChestplate(ItemHelper.createLeatherArmor(Material.LEATHER_CHESTPLATE, Color.LIME));
        equipment.setLeggings(ItemHelper.createLeatherArmor(Material.LEATHER_LEGGINGS, Color.LIME));
        equipment.setBoots(ItemHelper.createLeatherArmor(Material.LEATHER_BOOTS, Color.LIME));
        equipment.setItemInMainHand(ItemHelper.getSecretPresent());
        equipment.setItemInOffHand(ItemHelper.getSecretPresent());

        armorStand.addScoreboardTag(npcTag);
        return armorStand;
    }
}
