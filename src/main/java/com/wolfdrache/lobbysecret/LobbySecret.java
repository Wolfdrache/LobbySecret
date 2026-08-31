package com.wolfdrache.lobbysecret;

import com.wolfdrache.lobbysecret.commands.SecretHeadCommand;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import com.wolfdrache.lobbysecret.commands.LobbySecretCommand;
import com.wolfdrache.lobbysecret.helper.NpcHelper;
import com.wolfdrache.lobbysecret.listener.ConnectionListener;
import com.wolfdrache.lobbysecret.listener.InteractionListener;
import com.wolfdrache.lobbysecret.listener.LobbySecretListener;
import com.wolfdrache.lobbysecret.manager.CoinManager;
import com.wolfdrache.lobbysecret.manager.FileManager;
import com.wolfdrache.lobbysecret.manager.SecretManager;
import com.wolfdrache.lobbysecret.ui.LobbySecretGui;

import net.milkbowl.vault.economy.Economy;

public class LobbySecret extends JavaPlugin {

    private Economy economy;

    private FileManager fileManager;
    private CoinManager coinManager;
    private SecretManager secretManager;

    private LobbySecretGui lobbySecretGui;

    private ArmorStand npc;

    @Override
    public void onEnable(){
        if (!setupEconomy()) {
            getLogger().severe("Vault not found! Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        fileManager = new FileManager(this);
        coinManager = new CoinManager(economy);

        secretManager = new SecretManager(fileManager, coinManager);

        lobbySecretGui = new LobbySecretGui(secretManager);

        getServer().getPluginManager().registerEvents(lobbySecretGui, this);
        getServer().getPluginManager().registerEvents(new LobbySecretListener(secretManager), this);
        getServer().getPluginManager().registerEvents(new ConnectionListener(secretManager), this);
        getServer().getPluginManager().registerEvents(new InteractionListener(lobbySecretGui, this), this);

        getCommand("lobbysecretui").setExecutor(new LobbySecretCommand(lobbySecretGui));
        getCommand("secrethead").setExecutor(new SecretHeadCommand());

        Location npcLocation = fileManager.getNpcLocation();
        Chunk npcChunk = npcLocation.getChunk();
        if (!npcChunk.isLoaded()) {
            npcChunk.load();
        }
        this.npc = NpcHelper.summonArmorStandNpc(npcLocation);

        getLogger().info("LobbySecret has been enabled!");
    }
    
    @Override
    public void onDisable() {
        for (Player player : secretManager.playerSecrets.keySet()) {
            secretManager.savePlayerSecrets(player);
        }

        if (npc != null && !npc.isDead()) {
            Chunk npcChunk = npc.getLocation().getChunk();
            if (!npcChunk.isLoaded()) {
                npcChunk.load();
            }
            npc.remove();
            npcChunk.unload();
            npc = null;
        }

        getLogger().info("LobbySecret has been disabled!");
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }

        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return false;
        }

        economy = rsp.getProvider();
        return true;
    }
}