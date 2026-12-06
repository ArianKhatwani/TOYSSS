package ru.diamondland.toys;

import org.bukkit.event.*;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.entity.Entity;
import java.util.*;

public final class ToyProtectionManager implements Listener {
    private final DiamondToysPlugin plugin;
    public ToyProtectionManager(DiamondToysPlugin plugin){this.plugin=plugin;}
    private boolean toy(Entity e){return plugin.getPlacement().idFrom(e)!=null;}
    @EventHandler public void combust(EntityCombustEvent e){
        if(toy(e.getEntity()) && plugin.getConfig().getBoolean("settings.protect-from-fire",true)) e.setCancelled(true);
    }
    @EventHandler public void damage(EntityDamageEvent e){
        if(!toy(e.getEntity())) return;
        switch(e.getCause()) {
            case BLOCK_EXPLOSION, ENTITY_EXPLOSION -> {
                if(plugin.getConfig().getBoolean("settings.protect-from-explosions",true)) e.setCancelled(true);
            }
            case FIRE, FIRE_TICK, LAVA, HOT_FLOOR -> {
                if(plugin.getConfig().getBoolean("settings.protect-from-fire",true)) e.setCancelled(true);
            }
            default -> e.setCancelled(true);
        }
    }
    @EventHandler public void target(EntityTargetEvent e){if(toy(e.getEntity()))e.setCancelled(true);}
}
