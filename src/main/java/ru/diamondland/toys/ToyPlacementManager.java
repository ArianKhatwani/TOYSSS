package ru.diamondland.toys;

import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Transformation;
import org.joml.*;
import java.util.*;

public final class ToyPlacementManager {
    private final DiamondToysPlugin plugin;
    private final NamespacedKey placedKey,hitboxKey;
    public ToyPlacementManager(DiamondToysPlugin plugin){
        this.plugin=plugin; placedKey=new NamespacedKey(plugin,"placed_id"); hitboxKey=new NamespacedKey(plugin,"hitbox_id");
    }
    public boolean place(Player player,Location base,String toyId){
        ToyDefinition toy=plugin.getRegistry().get(toyId);
        if(toy==null) return false;
        if(!base.getBlock().isPassable() || !base.clone().add(0,1,0).getBlock().isPassable()) return false;
        Location loc=base.getBlock().getLocation().add(.5,.02,.5);
        loc.setYaw(player.getLocation().getYaw());
        ItemDisplay display=loc.getWorld().spawn(loc,ItemDisplay.class,e->{
            e.setItemStack(plugin.getItemFactory().create(toy,1));
            e.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            e.setBillboard(Display.Billboard.FIXED); e.setPersistent(true); e.setInvulnerable(true);
            e.setGravity(false); e.setShadowRadius(.25f); e.setViewRange(1.0f);
            e.setTransformation(new Transformation(new Vector3f(0,0,0),new AxisAngle4f(),
                new Vector3f(.68f,.68f,.68f),new AxisAngle4f()));
        });
        Interaction hit=loc.getWorld().spawn(loc,Interaction.class,e->{
            e.setInteractionWidth(0.9f); e.setInteractionHeight(1.25f); e.setResponsive(true);
            e.setPersistent(true); e.setInvulnerable(true);
        });
        UUID id=UUID.randomUUID();
        display.getPersistentDataContainer().set(placedKey,PersistentDataType.STRING,id.toString());
        hit.getPersistentDataContainer().set(hitboxKey,PersistentDataType.STRING,id.toString());
        plugin.getStorage().put(new ToyStorage.PlacedToy(id,toyId,player.getUniqueId(),loc.getWorld().getUID(),
            loc.getX(),loc.getY(),loc.getZ(),loc.getYaw(),display.getUniqueId(),hit.getUniqueId()));
        plugin.getStorage().save();
        plugin.getItemFactory().removeOne(player,player.getInventory().getItemInMainHand().getType()==Material.AIR?
            org.bukkit.inventory.EquipmentSlot.OFF_HAND:org.bukkit.inventory.EquipmentSlot.HAND);
        player.sendMessage(plugin.msg("placed"));
        loc.getWorld().playSound(loc,Sound.BLOCK_AMETHYST_BLOCK_CHIME,.7f,1.35f);
        return true;
    }
    public void restore(){
        for(ToyStorage.PlacedToy t:plugin.getStorage().all()){
            World w=Bukkit.getWorld(t.world()); if(w==null) continue;
            Entity existing=Bukkit.getEntity(t.display());
            Entity hitExisting=Bukkit.getEntity(t.hitbox());
            if(existing!=null) existing.remove();
            if(hitExisting!=null) hitExisting.remove();
            ToyDefinition def=plugin.getRegistry().get(t.toyId()); if(def==null) continue;
            Location loc=new Location(w,t.x(),t.y(),t.z(),t.yaw(),0);
            ItemDisplay d=w.spawn(loc,ItemDisplay.class,e->{
                e.setItemStack(plugin.getItemFactory().create(def,1)); e.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
                e.setPersistent(true); e.setInvulnerable(true); e.setGravity(false);
                e.setTransformation(new Transformation(new Vector3f(),new AxisAngle4f(),new Vector3f(.68f,.68f,.68f),new AxisAngle4f()));
            });
            Interaction h=w.spawn(loc,Interaction.class,e->{e.setInteractionWidth(.9f);e.setInteractionHeight(1.25f);e.setResponsive(true);e.setPersistent(true);e.setInvulnerable(true);});
            d.getPersistentDataContainer().set(placedKey,PersistentDataType.STRING,t.id().toString());
            h.getPersistentDataContainer().set(hitboxKey,PersistentDataType.STRING,t.id().toString());
            plugin.getStorage().put(new ToyStorage.PlacedToy(t.id(),t.toyId(),t.owner(),t.world(),t.x(),t.y(),t.z(),t.yaw(),d.getUniqueId(),h.getUniqueId()));
        }
        plugin.getStorage().save();
    }
    public UUID idFrom(Entity entity){
        String value=entity.getPersistentDataContainer().get(entity instanceof Interaction?hitboxKey:placedKey,PersistentDataType.STRING);
        try{return value==null?null:UUID.fromString(value);}catch(IllegalArgumentException ex){return null;}
    }
    public void remove(UUID id){
        ToyStorage.PlacedToy t=plugin.getStorage().remove(id); if(t==null)return;
        Entity d=Bukkit.getEntity(t.display()),h=Bukkit.getEntity(t.hitbox());
        if(d!=null)d.remove(); if(h!=null)h.remove(); plugin.getStorage().save();
    }
    public void rotate(UUID id,float degrees){
        ToyStorage.PlacedToy t=plugin.getStorage().get(id); if(t==null)return;
        Entity e=Bukkit.getEntity(t.display()); if(e instanceof ItemDisplay d){
            Location l=d.getLocation(); l.setYaw(l.getYaw()+degrees); d.teleport(l);
            plugin.getStorage().put(new ToyStorage.PlacedToy(t.id(),t.toyId(),t.owner(),t.world(),t.x(),t.y(),t.z(),l.getYaw(),t.display(),t.hitbox()));
            plugin.getStorage().save();
        }
    }
    public ItemDisplay display(UUID id){
        ToyStorage.PlacedToy t=plugin.getStorage().get(id);
        Entity e=t==null?null:Bukkit.getEntity(t.display());
        return e instanceof ItemDisplay d?d:null;
    }
}
