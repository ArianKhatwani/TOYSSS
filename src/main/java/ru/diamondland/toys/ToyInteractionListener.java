package ru.diamondland.toys;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import java.util.*;

public final class ToyInteractionListener implements Listener {
    private final DiamondToysPlugin plugin;
    public ToyInteractionListener(DiamondToysPlugin plugin){this.plugin=plugin;}
    @EventHandler(ignoreCancelled=true)
    public void place(PlayerInteractEvent e){
        if(e.getHand()!=EquipmentSlot.HAND || !e.getAction().isRightClick()) return;
        String id=plugin.getItemFactory().getToyId(e.getItem());
        if(id==null)return;
        e.setCancelled(true);
        if(!e.getPlayer().hasPermission("diamondtoys.use"))return;
        if(e.getClickedBlock()==null)return;
        Location target=e.getClickedBlock().getRelative(e.getBlockFace()).getLocation();
        if(!target.getBlock().isPassable()) {e.getPlayer().sendMessage(ChatColor.RED+"Здесь недостаточно места.");return;}
        plugin.getPlacement().place(e.getPlayer(),target,id);
    }
    @EventHandler(ignoreCancelled=true)
    public void interact(PlayerInteractEntityEvent e){
        Entity entity=e.getRightClicked();
        UUID id=plugin.getPlacement().idFrom(entity);
        if(id==null)return;
        e.setCancelled(true);
        ToyStorage.PlacedToy t=plugin.getStorage().get(id); if(t==null)return;
        Player p=e.getPlayer();
        boolean admin=p.hasPermission("diamondtoys.admin");
        if(!admin && !t.owner().equals(p.getUniqueId()) && !plugin.getConfig().getBoolean("settings.allow-public-petting",true)){
            p.sendMessage(plugin.msg("not-owner"));return;
        }
        if(p.isSneaking()){
            if(!admin && !t.owner().equals(p.getUniqueId())){p.sendMessage(plugin.msg("not-owner"));return;}
            if(p.getInventory().firstEmpty()==-1){p.sendMessage(plugin.msg("inventory-full"));return;}
            ToyDefinition def=plugin.getRegistry().get(t.toyId());
            if(def!=null)p.getInventory().addItem(plugin.getItemFactory().create(def,1));
            plugin.getPlacement().remove(id); p.sendMessage(plugin.msg("picked-up")); return;
        }
        ToyDefinition def=plugin.getRegistry().get(t.toyId()); if(def==null)return;
        ItemDisplay display=plugin.getPlacement().display(id);
        if(display!=null)plugin.getAnimations().react(display,t.toyId(),display.getLocation());
        p.sendMessage(plugin.msg("petted").replace("{toy}",def.name()));
    }
    @EventHandler public void quit(PlayerQuitEvent e){ }
}
