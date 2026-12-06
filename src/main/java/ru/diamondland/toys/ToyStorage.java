package ru.diamondland.toys;

import org.bukkit.*;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class ToyStorage {
    public record PlacedToy(UUID id,String toyId,UUID owner,UUID world,double x,double y,double z,float yaw,UUID display,UUID hitbox) {}
    private final DiamondToysPlugin plugin;
    private final Map<UUID,PlacedToy> placed=new LinkedHashMap<>();
    public ToyStorage(DiamondToysPlugin plugin){this.plugin=plugin;}
    public Collection<PlacedToy> all(){return Collections.unmodifiableCollection(placed.values());}
    public PlacedToy get(UUID id){return placed.get(id);}
    public void put(PlacedToy toy){placed.put(toy.id(),toy);}
    public PlacedToy remove(UUID id){return placed.remove(id);}
    public void load(){
        placed.clear(); File f=new File(plugin.getDataFolder(),"toys.yml");
        if(!f.exists()) return;
        YamlConfiguration y=YamlConfiguration.loadConfiguration(f);
        for(String key:y.getKeys(false)) try {
            String p=key+".";
            placed.put(UUID.fromString(key),new PlacedToy(UUID.fromString(key),y.getString(p+"toy"),
                UUID.fromString(y.getString(p+"owner")),UUID.fromString(y.getString(p+"world")),
                y.getDouble(p+"x"),y.getDouble(p+"y"),y.getDouble(p+"z"),(float)y.getDouble(p+"yaw"),
                UUID.fromString(y.getString(p+"display")),UUID.fromString(y.getString(p+"hitbox"))));
        } catch(Exception ex){plugin.getLogger().warning("Пропущена повреждённая запись игрушки "+key+": "+ex.getMessage());}
    }
    public void save(){
        try{
            if(!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            YamlConfiguration y=new YamlConfiguration();
            for(PlacedToy t:placed.values()){
                String p=t.id().toString()+".";
                y.set(p+"toy",t.toyId()); y.set(p+"owner",t.owner().toString()); y.set(p+"world",t.world().toString());
                y.set(p+"x",t.x()); y.set(p+"y",t.y()); y.set(p+"z",t.z()); y.set(p+"yaw",t.yaw());
                y.set(p+"display",t.display().toString()); y.set(p+"hitbox",t.hitbox().toString());
            }
            File target=new File(plugin.getDataFolder(),"toys.yml"), tmp=new File(plugin.getDataFolder(),"toys.yml.tmp");
            y.save(tmp);
            try{Files.move(tmp.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);}
            catch(AtomicMoveNotSupportedException e){Files.move(tmp.toPath(),target.toPath(),StandardCopyOption.REPLACE_EXISTING);}
        }catch(IOException e){plugin.getLogger().severe("Не удалось сохранить игрушки: "+e.getMessage());}
    }
}
