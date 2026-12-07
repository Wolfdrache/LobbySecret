package com.wolfdrache.lobbysecret.LobbySecrets.helper;

import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.EulerAngle;

import com.wolfdrache.helper.Helper;
import com.wolfdrache.lobbysecret.General.helper.ItemHelper;

public class NpcHelper {
    public static final ItemStack SecretHead = ItemHelper.createTexturedHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTcxNWY1MzdmZTdhZjZmNWFhNmViOThhZDY5MDJjMTNkMDVmYjM2YzE2YjMxMWVkODMyYjA5YjU5ODgyOCJ9fX0=");

    public static final String npcTag = "LobbySecretNPC";

    private static ArmorStand lastSummonedNpc;

    public static void summonArmorStandNpc(Location location) {
        removeAllSummonedNpcs(location);
        
        Chunk npcChunk = location.getChunk();
        if (!npcChunk.isLoaded()) {
            npcChunk.load();
        }

        ArmorStand armorStand = location.getWorld().spawn(location, ArmorStand.class);
        armorStand.customName(Helper.createComponent("§aLobby Secret NPC"));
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
        equipment.setHelmet(SecretHead);
        equipment.setChestplate(ItemHelper.createLeatherArmor(Material.LEATHER_CHESTPLATE, Color.LIME));
        equipment.setLeggings(ItemHelper.createLeatherArmor(Material.LEATHER_LEGGINGS, Color.LIME));
        equipment.setBoots(ItemHelper.createLeatherArmor(Material.LEATHER_BOOTS, Color.LIME));
        equipment.setItemInMainHand(SecretHead);
        equipment.setItemInOffHand(SecretHead);

        armorStand.addScoreboardTag(npcTag);
        lastSummonedNpc = armorStand;
    }

    public static void removeLastSummonedNpc() {
        if (lastSummonedNpc != null && !lastSummonedNpc.isDead()) {
            Chunk npcChunk = lastSummonedNpc.getLocation().getChunk();
            if (!npcChunk.isLoaded()) {
                npcChunk.load();
            }
            lastSummonedNpc.remove();
            npcChunk.unload();
            lastSummonedNpc = null;
        }
    }

    public static void removeAllSummonedNpcs(Location location) {
        if (lastSummonedNpc != null) {
            Chunk npcChunk = location.getChunk();
            if (!npcChunk.isLoaded()) {
                npcChunk.load();
            }
            for (Entity entity : npcChunk.getEntities()) {
                if (entity instanceof ArmorStand && entity.getScoreboardTags().contains(npcTag)) {
                    entity.remove();
                }
            }
            npcChunk.unload();
            lastSummonedNpc = null;
        }
    }
    public static void removeAllSummonedNpcs() {
        if (lastSummonedNpc != null) {
            removeAllSummonedNpcs(lastSummonedNpc.getLocation());
        }
    }
}
