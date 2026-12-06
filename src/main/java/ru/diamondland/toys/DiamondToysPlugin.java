package ru.diamondland.toys;

import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;

public final class DiamondToysPlugin extends JavaPlugin {
    private ToyRegistry registry; private ToyItemFactory itemFactory; private ToyStorage storage;
    private ToyPlacementManager placement; private ToyAnimationManager animations; private ToyMenu menu;
    @Override public void onEnable(){
        saveDefaultConfig(); if(!new File(getDataFolder(),"messages.yml").exists())saveResource("messages.yml",false);
        registry=new ToyRegistry(); itemFactory=new ToyItemFactory(this); storage=new ToyStorage(this);
        placement=new ToyPlacementManager(this); animations=new ToyAnimationManager(this); menu=new ToyMenu(this);
        ToyCommand command=new ToyCommand(this);getCommand("toys").setExecutor(command);getCommand("toys").setTabCompleter(command);
        getServer().getPluginManager().registerEvents(new ToyInteractionListener(this),this);
        getServer().getPluginManager().registerEvents(menu,this);
        getServer().getPluginManager().registerEvents(new ToyProtectionManager(this),this);
        new ToyManager(this).start();
        getLogger().info("DiamondToys 1.0.0 enabled. Registered "+registry.all().size()+" toys.");
    }
    @Override public void onDisable(){if(storage!=null)storage.save();}
    public String msg(String key){
        var y=org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(new File(getDataFolder(),"messages.yml"));
        return ChatColor.translateAlternateColorCodes('&',y.getString(key,"&c"+key));
    }
    public ToyRegistry getRegistry(){return registry;} public ToyItemFactory getItemFactory(){return itemFactory;}
    public ToyStorage getStorage(){return storage;} public ToyPlacementManager getPlacement(){return placement;}
    public ToyAnimationManager getAnimations(){return animations;} public ToyMenu getMenu(){return menu;}
}
